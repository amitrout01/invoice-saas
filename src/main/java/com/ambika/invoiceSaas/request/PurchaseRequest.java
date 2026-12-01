package com.ambika.invoiceSaas.request;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PurchaseRequest {
    @NotNull(message = "Supplier ID is required")
    private Long supplierId;
    private String purchaseBillNumber;
    @NotNull(message = "Purchase date is required")
    private LocalDate purchaseDate;
    private LocalDate dueDate;
    private Double discountAmount = 0.0;
    private Double paidAmount = 0.0;
    private String paymentMode = "Cash";
    private String notes;
    private List<PurchaseItemRequest> items = new ArrayList<>();

    public PurchaseRequest() {}

    public Long getSupplierId() { return supplierId; }
    public void setSupplierId(Long supplierId) { this.supplierId = supplierId; }

    public String getPurchaseBillNumber() { return purchaseBillNumber; }
    public void setPurchaseBillNumber(String purchaseBillNumber) { this.purchaseBillNumber = purchaseBillNumber; }

    public LocalDate getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(LocalDate purchaseDate) { this.purchaseDate = purchaseDate; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public Double getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(Double discountAmount) { this.discountAmount = discountAmount; }

    public Double getPaidAmount() { return paidAmount; }
    public void setPaidAmount(Double paidAmount) { this.paidAmount = paidAmount; }

    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public List<PurchaseItemRequest> getItems() { return items; }
    public void setItems(List<PurchaseItemRequest> items) { this.items = items; }
}
