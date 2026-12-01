package com.ambika.invoiceSaas.response;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LedgerStatementResponse {
    private String partyType; // Customer or Supplier
    private Long partyId;
    private String partyName;
    private String mobile;
    private String gstNumber;
    private Double totalBilled = 0.0;
    private Double totalPaid = 0.0;
    private Double closingBalance = 0.0;
    private List<LedgerEntryResponse> entries = new ArrayList<>();

    public LedgerStatementResponse() {}

    public String getPartyType() { return partyType; }
    public void setPartyType(String partyType) { this.partyType = partyType; }

    public Long getPartyId() { return partyId; }
    public void setPartyId(Long partyId) { this.partyId = partyId; }

    public String getPartyName() { return partyName; }
    public void setPartyName(String partyName) { this.partyName = partyName; }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public String getGstNumber() { return gstNumber; }
    public void setGstNumber(String gstNumber) { this.gstNumber = gstNumber; }

    public Double getTotalBilled() { return totalBilled; }
    public void setTotalBilled(Double totalBilled) { this.totalBilled = totalBilled; }

    public Double getTotalPaid() { return totalPaid; }
    public void setTotalPaid(Double totalPaid) { this.totalPaid = totalPaid; }

    public Double getClosingBalance() { return closingBalance; }
    public void setClosingBalance(Double closingBalance) { this.closingBalance = closingBalance; }

    public List<LedgerEntryResponse> getEntries() { return entries; }
    public void setEntries(List<LedgerEntryResponse> entries) { this.entries = entries; }
}
