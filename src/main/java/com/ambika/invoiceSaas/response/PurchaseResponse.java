package com.ambika.invoiceSaas.response;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PurchaseResponse {
    private Long id;
    private String purchaseBillNumber;
    private Long supplierId;
    private String supplierName;
    private String supplierMobile;
    private LocalDate purchaseDate;
    private LocalDate dueDate;
    private Double subTotal;
    private Double taxAmount;
    private Double discountAmount;
    private Double totalAmount;
    private Double paidAmount;
    private Double balanceAmount;
    private String status;
    private String paymentMode;
    private String notes;
    private List<PurchaseItemResponse> items = new ArrayList<>();

    public PurchaseResponse() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPurchaseBillNumber() { return purchaseBillNumber; }
    public void setPurchaseBillNumber(String purchaseBillNumber) { this.purchaseBillNumber = purchaseBillNumber; }

    public Long getSupplierId() { return supplierId; }
    public void setSupplierId(Long supplierId) { this.supplierId = supplierId; }

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }

    public String getSupplierMobile() { return supplierMobile; }
    public void setSupplierMobile(String supplierMobile) { this.supplierMobile = supplierMobile; }

    public LocalDate getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(LocalDate purchaseDate) { this.purchaseDate = purchaseDate; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public Double getSubTotal() { return subTotal; }
    public void setSubTotal(Double subTotal) { this.subTotal = subTotal; }

    public Double getTaxAmount() { return taxAmount; }
    public void setTaxAmount(Double taxAmount) { this.taxAmount = taxAmount; }

    public Double getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(Double discountAmount) { this.discountAmount = discountAmount; }

    public Double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }

    public Double getPaidAmount() { return paidAmount; }
    public void setPaidAmount(Double paidAmount) { this.paidAmount = paidAmount; }

    public Double getBalanceAmount() { return balanceAmount; }
    public void setBalanceAmount(Double balanceAmount) { this.balanceAmount = balanceAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public List<PurchaseItemResponse> getItems() { return items; }
    public void setItems(List<PurchaseItemResponse> items) { this.items = items; }
}
