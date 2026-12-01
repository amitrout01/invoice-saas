package com.ambika.invoiceSaas.request;

import jakarta.validation.constraints.NotNull;

public class CreditNoteItemRequest {

    @NotNull(message = "Invoice Item ID is required")
    private Long invoiceItemId;

    @NotNull(message = "Return quantity is required")
    private Integer returnQuantity;

    public CreditNoteItemRequest() {}

    public Long getInvoiceItemId() { return invoiceItemId; }
    public void setInvoiceItemId(Long invoiceItemId) { this.invoiceItemId = invoiceItemId; }

    public Integer getReturnQuantity() { return returnQuantity; }
    public void setReturnQuantity(Integer returnQuantity) { this.returnQuantity = returnQuantity; }
}
