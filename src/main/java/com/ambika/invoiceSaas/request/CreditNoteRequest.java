package com.ambika.invoiceSaas.request;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CreditNoteRequest {

    @NotNull(message = "Invoice ID is required")
    private Long invoiceId;

    private LocalDate returnDate;
    private String reason;

    @NotNull(message = "Refund type is required (CASH or STORE_CREDIT)")
    private String refundType; // CASH, STORE_CREDIT

    private List<CreditNoteItemRequest> items = new ArrayList<>();

    public CreditNoteRequest() {}

    public Long getInvoiceId() { return invoiceId; }
    public void setInvoiceId(Long invoiceId) { this.invoiceId = invoiceId; }

    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getRefundType() { return refundType; }
    public void setRefundType(String refundType) { this.refundType = refundType; }

    public List<CreditNoteItemRequest> getItems() { return items; }
    public void setItems(List<CreditNoteItemRequest> items) { this.items = items; }
}
