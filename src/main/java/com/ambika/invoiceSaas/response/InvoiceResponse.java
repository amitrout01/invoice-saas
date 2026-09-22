package com.ambika.invoiceSaas.response;

import com.ambika.invoiceSaas.entity.Invoice;
import java.time.LocalDate;

public class InvoiceResponse {

	private String id;
	private String invoiceNumber;
	private String customerName;
	private LocalDate invoiceDate;
	private LocalDate dueDate;
	private Double totalAmount;
	private Double paidAmount;
	private Double balanceAmount;
	private String status;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getInvoiceNumber() {
		return invoiceNumber;
	}

	public void setInvoiceNumber(String invoiceNumber) {
		this.invoiceNumber = invoiceNumber;
	}

	public String getCustomerName() {
		return customerName;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public LocalDate getInvoiceDate() {
		return invoiceDate;
	}

	public void setInvoiceDate(LocalDate invoiceDate) {
		this.invoiceDate = invoiceDate;
	}

	public LocalDate getDueDate() {
		return dueDate;
	}

	public void setDueDate(LocalDate dueDate) {
		this.dueDate = dueDate;
	}

	public Double getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(Double totalAmount) {
		this.totalAmount = totalAmount;
	}

	public Double getPaidAmount() {
		return paidAmount;
	}

	public void setPaidAmount(Double paidAmount) {
		this.paidAmount = paidAmount;
	}

	public Double getBalanceAmount() {
		return balanceAmount;
	}

	public void setBalanceAmount(Double balanceAmount) {
		this.balanceAmount = balanceAmount;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	@Override
	public String toString() {
		return "InvoiceResponse [id=" + id + ", invoiceNumber=" + invoiceNumber + ", customerName=" + customerName
				+ ", invoiceDate=" + invoiceDate + ", dueDate=" + dueDate + ", totalAmount=" + totalAmount
				+ ", paidAmount=" + paidAmount + ", balanceAmount=" + balanceAmount + ", status=" + status + "]";
	}

}
