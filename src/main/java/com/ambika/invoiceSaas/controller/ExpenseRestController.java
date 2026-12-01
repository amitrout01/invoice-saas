package com.ambika.invoiceSaas.controller;

import com.ambika.invoiceSaas.dto.ExpenseRequest;
import com.ambika.invoiceSaas.dto.ExpenseResponse;
import com.ambika.invoiceSaas.entity.User;
import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.security.SecurityContextUtil;
import com.ambika.invoiceSaas.service.ExpenseService;
import com.ambika.invoiceSaas.util.ResponseUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/expenses")
public class ExpenseRestController {

    @Autowired
    private ExpenseService expenseService;

    @Autowired
    private SecurityContextUtil securityContextUtil;

    @PostMapping
    public ResponseEntity<ApiResponse<ExpenseResponse>> createExpense(@RequestBody ExpenseRequest request) {
        User user = securityContextUtil.getLoggedInUser();
        if (user == null) {
            return ResponseEntity.status(401).body(ResponseUtil.unauthorized("User not authenticated"));
        }
        try {
            ExpenseResponse response = expenseService.createExpense(request, user);
            return ResponseEntity.ok(ResponseUtil.success("Expense recorded successfully", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ResponseUtil.badRequest(e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getAllExpenses() {
        User user = securityContextUtil.getLoggedInUser();
        if (user == null) {
            return ResponseEntity.status(401).body(ResponseUtil.unauthorized("User not authenticated"));
        }
        List<ExpenseResponse> list = expenseService.getAllExpenses(user);
        return ResponseEntity.ok(ResponseUtil.success("Expenses fetched successfully", list));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteExpense(@PathVariable Long id) {
        User user = securityContextUtil.getLoggedInUser();
        if (user == null) {
            return ResponseEntity.status(401).body(ResponseUtil.unauthorized("User not authenticated"));
        }
        try {
            expenseService.deleteExpense(id, user);
            return ResponseEntity.ok(ResponseUtil.success("Expense deleted successfully", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ResponseUtil.badRequest(e.getMessage()));
        }
    }
}
