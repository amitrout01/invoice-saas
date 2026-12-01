package com.ambika.invoiceSaas.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {

	@GetMapping("/login")
	public String login() {
		return "auth/login";
	}

	@GetMapping("/signup")
	public String signup() {
		return "auth/signup";
	}

	@GetMapping("/dashboard")
	public String dashboard() {
		return "dashboard/dashboard";
	}

	@GetMapping("/customers")
	public String customers() {
		return "customer/customers";
	}

	@GetMapping("/customers/add")
	public String addCustomer() {
		return "customer/add-customer";
	}
	
	@GetMapping("/products")
	public String products() {
		return "products/products";
	}
	
	@GetMapping("/products/add")
	public String addProducts() {
		return "products/add-product";
	}
	
	@GetMapping("/invoice")
	public String invoice() {
		return "invoice/invoice";
	}

	@GetMapping("/invoices")
	public String invoicesRedirect() {
		return "invoice/invoice";
	}

	@GetMapping("/invoice/create")
	public String createInvoice() {
		return "invoice/create-invoice";
	}

	@GetMapping("/invoices/create")
	public String createInvoiceAlias() {
		return "invoice/create-invoice";
	}

	@GetMapping("/suppliers")
	public String suppliers() {
		return "supplier/suppliers";
	}

	@GetMapping("/purchases")
	public String purchases() {
		return "purchase/purchases";
	}

	@GetMapping("/purchases/create")
	public String createPurchase() {
		return "purchase/create-purchase";
	}

	@GetMapping("/ledger")
	public String ledger() {
		return "ledger/ledger";
	}

	@GetMapping("/expenses")
	public String expenses() {
		return "expense/expenses";
	}

	@GetMapping("/payments")
	public String payments() {
		return "payment/payments";
	}

	@GetMapping("/subscription")
	public String subscription() {
		return "subscription/subscription";
	}

	@GetMapping("/reports")
	public String reports() {
		return "report/reports";
	}

	@GetMapping("/sales-returns")
	public String salesReturns() {
		return "invoice/sales-returns";
	}

	@GetMapping("/credit-notes")
	public String creditNotes() {
		return "invoice/sales-returns";
	}

	@GetMapping("/delivery-challans")
	public String deliveryChallans() {
		return "invoice/delivery-challans";
	}

	@GetMapping("/proforma")
	public String proformaInvoices() {
		return "invoice/quotations";
	}

	@GetMapping("/purchase-returns")
	public String purchaseReturns() {
		return "purchase/purchases";
	}

	@GetMapping("/debit-notes")
	public String debitNotes() {
		return "purchase/purchases";
	}

	@GetMapping("/purchase-orders")
	public String purchaseOrders() {
		return "purchase/purchases";
	}

	@GetMapping("/forgot-password")
	public String forgotPassword() {
		return "auth/forgot-password";
	}

	@org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/admin/audit-logs")
	public String auditLogsPage() {
		return "admin/audit-logs";
	}
}
