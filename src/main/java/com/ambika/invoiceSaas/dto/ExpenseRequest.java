package com.ambika.invoiceSaas.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ExpenseRequest {
    private String category;
    private BigDecimal amount;
    private LocalDate expenseDate;
    private String paymentMode;
    private String description;

    public ExpenseRequest() {}

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public LocalDate getExpenseDate() { return expenseDate; }
    public void setExpenseDate(LocalDate expenseDate) { this.expenseDate = expenseDate; }

    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
