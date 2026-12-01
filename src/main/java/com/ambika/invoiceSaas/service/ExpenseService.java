package com.ambika.invoiceSaas.service;

import com.ambika.invoiceSaas.dto.ExpenseRequest;
import com.ambika.invoiceSaas.dto.ExpenseResponse;
import com.ambika.invoiceSaas.entity.Expense;
import com.ambika.invoiceSaas.entity.User;
import com.ambika.invoiceSaas.repository.ExpenseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ExpenseService {

    private static final Logger log = LoggerFactory.getLogger(ExpenseService.class);

    @Autowired
    private ExpenseRepository expenseRepository;

    @Transactional
    public ExpenseResponse createExpense(ExpenseRequest request, User user) {
        String userTag = user != null ? (user.getMobileNumber() != null ? user.getMobileNumber() : user.getEmail()) : "system";
        String expenseNumber = "EXP-" + System.currentTimeMillis() % 1000000;
        log.info("[AUDIT-EXPENSE-CREATE] [Mobile: {}] Recording expense: {} | Category: {} | Amount: ₹{} | Mode: {}", 
                userTag, expenseNumber, request.getCategory(), request.getAmount(), request.getPaymentMode());

        Expense expense = new Expense();
        expense.setExpenseNumber(expenseNumber);
        expense.setCategory(request.getCategory());
        expense.setAmount(request.getAmount());
        expense.setExpenseDate(request.getExpenseDate() != null ? request.getExpenseDate() : LocalDate.now());
        expense.setPaymentMode(request.getPaymentMode() != null ? request.getPaymentMode() : "CASH");
        expense.setDescription(request.getDescription());
        expense.setUser(user);

        Expense saved = expenseRepository.save(expense);
        log.info("[AUDIT-EXPENSE-SUCCESS] [User: {}] Expense saved with ID: {}", userTag, saved.getId());
        return mapToResponse(saved);
    }

    public List<ExpenseResponse> getAllExpenses(User user) {
        return expenseRepository.findByUserOrderByExpenseDateDesc(user)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteExpense(Long id, User user) {
        String userTag = user != null ? (user.getMobileNumber() != null ? user.getMobileNumber() : user.getEmail()) : "system";
        log.info("[AUDIT-EXPENSE-DELETE] [Mobile: {}] Deleting expense ID: {}", userTag, id);
        Expense expense = expenseRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> {
                    log.warn("[AUDIT-EXPENSE-FAIL] [User: {}] Expense not found with ID: {}", userTag, id);
                    return new RuntimeException("Expense not found");
                });
        expenseRepository.delete(expense);
        log.info("[AUDIT-EXPENSE-DELETED] [User: {}] Expense ID: {} ({}) deleted successfully", userTag, id, expense.getExpenseNumber());
    }

    private ExpenseResponse mapToResponse(Expense expense) {
        ExpenseResponse res = new ExpenseResponse();
        res.setId(expense.getId());
        res.setExpenseNumber(expense.getExpenseNumber());
        res.setCategory(expense.getCategory());
        res.setAmount(expense.getAmount());
        res.setExpenseDate(expense.getExpenseDate());
        res.setPaymentMode(expense.getPaymentMode());
        res.setDescription(expense.getDescription());
        return res;
    }
}
