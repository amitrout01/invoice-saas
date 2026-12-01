package com.ambika.invoiceSaas.response;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CreditNoteResponse {

    private Long id;
    private String creditNoteNumber;
    private Long invoiceId;
    private String invoiceNumber;
    private Long customerId;
    private String customerName;
    private LocalDate returnDate;
    private String reason;
    private String refundType;
    private Double refundAmount;
    private String status;

    private List<CreditNoteItemResponse> items = new ArrayList<>();

    public CreditNoteResponse() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCreditNoteNumber() { return creditNoteNumber; }
    public void setCreditNoteNumber(String creditNoteNumber) { this.creditNoteNumber = creditNoteNumber; }

    public Long getInvoiceId() { return invoiceId; }
    public void setInvoiceId(Long invoiceId) { this.invoiceId = invoiceId; }

    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getRefundType() { return refundType; }
    public void setRefundType(String refundType) { this.refundType = refundType; }

    public Double getRefundAmount() { return refundAmount; }
    public void setRefundAmount(Double refundAmount) { this.refundAmount = refundAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<CreditNoteItemResponse> getItems() { return items; }
    public void setItems(List<CreditNoteItemResponse> items) { this.items = items; }
}
