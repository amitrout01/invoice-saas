package com.ambika.invoiceSaas.service;

import com.ambika.invoiceSaas.entity.*;
import com.ambika.invoiceSaas.repository.*;
import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.response.LedgerEntryResponse;
import com.ambika.invoiceSaas.response.LedgerStatementResponse;
import com.ambika.invoiceSaas.security.SecurityContextUtil;
import com.ambika.invoiceSaas.util.ResponseUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class LedgerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private CreditNoteRepository creditNoteRepository;

    @Autowired
    private PurchaseRepository purchaseRepository;

    @Autowired
    private PaymentTransactionRepository paymentTransactionRepository;

    @Autowired
    private SecurityContextUtil securityContextUtil;

    public ApiResponse<LedgerStatementResponse> getCustomerLedger(Long customerId) {
        User user = securityContextUtil.getLoggedInUser();
        Optional<Customer> custOpt = user != null ? customerRepository.findByIdAndUser(customerId, user) : customerRepository.findById(customerId);

        if (custOpt.isEmpty()) {
            return ResponseUtil.notFound("Customer not found with ID: " + customerId);
        }

        Customer customer = custOpt.get();
        LedgerStatementResponse response = new LedgerStatementResponse();
        response.setPartyType("Customer");
        response.setPartyId(customer.getId());
        response.setPartyName(customer.getCustomerName());
        response.setMobile(customer.getMobile());
        response.setGstNumber(customer.getGstNumber());

        List<LedgerEntryResponse> entries = new ArrayList<>();
        List<Invoice> invoices = user != null ? invoiceRepository.findByCustomerAndUser(customer, user) : invoiceRepository.findByCustomer(customer);

        double totalBilled = 0.0;
        double totalPaid = 0.0;

        for (Invoice inv : invoices) {
            totalBilled += inv.getTotalAmount();
            totalPaid += inv.getPaidAmount();

            // 1. Debit Entry: Invoice Billed
            entries.add(new LedgerEntryResponse(
                    inv.getInvoiceDate(),
                    "Sales Invoice",
                    inv.getInvoiceNumber(),
                    inv.getTotalAmount(),
                    0.0,
                    0.0,
                    "Total billed amount"
            ));

            // 2. Credit Entry: Payment Received
            if (inv.getPaidAmount() > 0) {
                entries.add(new LedgerEntryResponse(
                        inv.getInvoiceDate(),
                        "Payment Received",
                        inv.getInvoiceNumber(),
                        0.0,
                        inv.getPaidAmount(),
                        0.0,
                        "Received against invoice"
                ));
            }
        }

        // 3. Credit Note / Returns
        List<CreditNote> creditNotes = user != null ? creditNoteRepository.findByUser(user) : creditNoteRepository.findAll();
        for (CreditNote cn : creditNotes) {
            if (cn.getCustomer() != null && cn.getCustomer().getId().equals(customerId)) {
                entries.add(new LedgerEntryResponse(
                        cn.getReturnDate(),
                        "Credit Note (Return)",
                        cn.getCreditNoteNumber(),
                        0.0,
                        cn.getRefundAmount(),
                        0.0,
                        "Sales return refund / credit"
                ));
            }
        }

        // 4. Standalone Payment In (उधारी जमा / Wasooli)
        if (user != null) {
            List<PaymentTransaction> payIns = paymentTransactionRepository.findByUserAndTypeOrderByPaymentDateDesc(user, "PAYMENT_IN");
            for (PaymentTransaction p : payIns) {
                if (p.getCustomer() != null && p.getCustomer().getId().equals(customerId)) {
                    double amt = p.getAmount() != null ? p.getAmount().doubleValue() : 0.0;
                    totalPaid += amt;
                    entries.add(new LedgerEntryResponse(
                            p.getPaymentDate(),
                            "Payment In (" + p.getPaymentMode() + ")",
                            p.getTransactionNumber(),
                            0.0,
                            amt,
                            0.0,
                            p.getNotes() != null ? p.getNotes() : "Customer dues receipt"
                    ));
                }
            }
        }

        // Sort by date ascending
        entries.sort(Comparator.comparing(LedgerEntryResponse::getDate));

        // Calculate running balance
        double running = 0.0;
        for (LedgerEntryResponse entry : entries) {
            running += (entry.getDebit() - entry.getCredit());
            entry.setRunningBalance(running);
        }

        response.setTotalBilled(totalBilled);
        response.setTotalPaid(totalPaid);
        response.setClosingBalance(running);
        response.setEntries(entries);

        return ResponseUtil.success("Customer ledger retrieved successfully", response);
    }

    public ApiResponse<LedgerStatementResponse> getSupplierLedger(Long supplierId) {
        User user = securityContextUtil.getLoggedInUser();
        Optional<Supplier> supOpt = user != null ? supplierRepository.findByIdAndUser(supplierId, user) : supplierRepository.findById(supplierId);

        if (supOpt.isEmpty()) {
            return ResponseUtil.notFound("Supplier not found with ID: " + supplierId);
        }

        Supplier supplier = supOpt.get();
        LedgerStatementResponse response = new LedgerStatementResponse();
        response.setPartyType("Supplier");
        response.setPartyId(supplier.getId());
        response.setPartyName(supplier.getSupplierName());
        response.setMobile(supplier.getMobile());
        response.setGstNumber(supplier.getGstNumber());

        List<LedgerEntryResponse> entries = new ArrayList<>();
        List<Purchase> purchases = user != null ? purchaseRepository.findBySupplierAndUser(supplier, user) : purchaseRepository.findBySupplier(supplier);

        double totalPurchased = 0.0;
        double totalPaidToSupplier = 0.0;

        for (Purchase p : purchases) {
            totalPurchased += p.getTotalAmount();
            totalPaidToSupplier += p.getPaidAmount();

            // Credit: Supplier bill (we owe them)
            entries.add(new LedgerEntryResponse(
                    p.getPurchaseDate(),
                    "Purchase Bill",
                    p.getPurchaseBillNumber(),
                    0.0,
                    p.getTotalAmount(),
                    0.0,
                    "Inward inventory purchase"
            ));

            // Debit: Payment made to supplier
            if (p.getPaidAmount() > 0) {
                entries.add(new LedgerEntryResponse(
                        p.getPurchaseDate(),
                        "Payment Out",
                        p.getPurchaseBillNumber(),
                        p.getPaidAmount(),
                        0.0,
                        0.0,
                        "Paid to supplier"
                ));
            }
        }

        // Standalone Payment Out (सप्लायर भुगतान)
        if (user != null) {
            List<PaymentTransaction> payOuts = paymentTransactionRepository.findByUserAndTypeOrderByPaymentDateDesc(user, "PAYMENT_OUT");
            for (PaymentTransaction p : payOuts) {
                if (p.getSupplier() != null && p.getSupplier().getId().equals(supplierId)) {
                    double amt = p.getAmount() != null ? p.getAmount().doubleValue() : 0.0;
                    totalPaidToSupplier += amt;
                    entries.add(new LedgerEntryResponse(
                            p.getPaymentDate(),
                            "Payment Out (" + p.getPaymentMode() + ")",
                            p.getTransactionNumber(),
                            amt,
                            0.0,
                            0.0,
                            p.getNotes() != null ? p.getNotes() : "Supplier dues payment"
                    ));
                }
            }
        }

        entries.sort(Comparator.comparing(LedgerEntryResponse::getDate));

        double running = 0.0;
        for (LedgerEntryResponse entry : entries) {
            running += (entry.getCredit() - entry.getDebit());
            entry.setRunningBalance(running);
        }

        response.setTotalBilled(totalPurchased);
        response.setTotalPaid(totalPaidToSupplier);
        response.setClosingBalance(running); // Balance due to supplier
        response.setEntries(entries);

        return ResponseUtil.success("Supplier ledger retrieved successfully", response);
    }
}
