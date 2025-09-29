package com.adarsh.ExpenseService.service;

import com.adarsh.ExpenseService.dto.ExpenseDto;
import com.adarsh.ExpenseService.entities.Expense;
import com.adarsh.ExpenseService.repository.ExpenseRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@AllArgsConstructor
public class ExpenseService {

    private ExpenseRepository expenseRepository;

    private ObjectMapper objectMapper = new ObjectMapper();

    public boolean createCurrency(ExpenseDto expenseDto){
        setCurrency(expenseDto);
        try{
             expenseRepository.save(objectMapper.convertValue(expenseDto, Expense.class));
             return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean updateExpense( ExpenseDto expenseDto ){
        Optional<Expense> expenseFoundOpt = expenseRepository.findByUserIdAndExternalId(expenseDto.getUserId(),expenseDto.getExternalId());
        if(expenseFoundOpt.isEmpty()){
            return false;
        }
        Expense expense = expenseFoundOpt.get();
        expense.setCurrency(Strings.isNotBlank(expenseDto.getCurrency()) ? expenseDto.getCurrency() : expense.getCurrency() );
        expense.setMerchant(Strings.isNotBlank(expenseDto.getMerchant()) ? expenseDto.getMerchant() : expense.getMerchant() );
        expense.setAmount( expenseDto.getAmount() );
        expenseRepository.save(expense);
        return true;
    }

    public List<ExpenseDto> getExpenses(String userId){
        List<Expense> expenseList = expenseRepository.findByUserId(userId);
        return objectMapper.convertValue(expenseList, new TypeReference<List<ExpenseDto>>() { });
    }

    public List<ExpenseDto> getExpensesByUserIdAndTimeRange(String userId, Timestamp startTime, Timestamp endTime) {
        List<Expense> expenseList = expenseRepository.findByUserIdAndCreatedAtBetween(userId, startTime, endTime);
        return objectMapper.convertValue(expenseList, new TypeReference<List<ExpenseDto>>() { } );
    }

    private void setCurrency(ExpenseDto expenseDto) {
        if(Objects.isNull(expenseDto.getCurrency())){
            expenseDto.setCurrency("inr");
        }
    }
}
