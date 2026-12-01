package com.ambika.invoiceSaas.response;

import java.time.LocalDate;

public class LedgerEntryResponse {
    private LocalDate date;
    private String type; // Sale, Return, Purchase, Payment
    private String referenceNo; // Invoice No / Bill No / CN No
    private Double debit = 0.0;
    private Double credit = 0.0;
    private Double runningBalance = 0.0;
    private String notes;

    public LedgerEntryResponse() {}

    public LedgerEntryResponse(LocalDate date, String type, String referenceNo, Double debit, Double credit, Double runningBalance, String notes) {
        this.date = date;
        this.type = type;
        this.referenceNo = referenceNo;
        this.debit = debit;
        this.credit = credit;
        this.runningBalance = runningBalance;
        this.notes = notes;
    }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getReferenceNo() { return referenceNo; }
    public void setReferenceNo(String referenceNo) { this.referenceNo = referenceNo; }

    public Double getDebit() { return debit; }
    public void setDebit(Double debit) { this.debit = debit; }

    public Double getCredit() { return credit; }
    public void setCredit(Double credit) { this.credit = credit; }

    public Double getRunningBalance() { return runningBalance; }
    public void setRunningBalance(Double runningBalance) { this.runningBalance = runningBalance; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
