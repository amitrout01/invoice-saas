package com.ambika.invoiceSaas.service;

import com.ambika.invoiceSaas.dto.PaymentRequest;
import com.ambika.invoiceSaas.dto.PaymentResponse;
import com.ambika.invoiceSaas.entity.*;
import com.ambika.invoiceSaas.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    @Autowired
    private PaymentTransactionRepository paymentTransactionRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Transactional
    public PaymentResponse recordPayment(PaymentRequest request, User user) {
        String type = request.getType(); // PAYMENT_IN or PAYMENT_OUT
        String userTag = user != null ? (user.getMobileNumber() != null ? user.getMobileNumber() : user.getEmail()) : "system";
        log.info("[AUDIT-PAYMENT-START] [Mobile: {}] Recording {} for amount: ₹{} via mode: {}", 
                userTag, type, request.getAmount(), request.getPaymentMode());

        String txnNumber = (type.equalsIgnoreCase("PAYMENT_IN") ? "PAYIN-" : "PAYOUT-") + (System.currentTimeMillis() % 1000000);
        
        Customer customer = null;
        Supplier supplier = null;

        if ("PAYMENT_IN".equalsIgnoreCase(type)) {
            if (request.getCustomerId() == null) {
                log.warn("[AUDIT-PAYMENT-FAIL] [User: {}] Customer ID is null for PAYMENT_IN", userTag);
                throw new IllegalArgumentException("Customer is required for Payment In (उधारी जमा)");
            }
            customer = customerRepository.findByIdAndUser(request.getCustomerId(), user)
                    .orElseThrow(() -> {
                        log.warn("[AUDIT-PAYMENT-FAIL] [User: {}] Customer not found with ID: {}", userTag, request.getCustomerId());
                        return new RuntimeException("Customer not found");
                    });

            // Auto-settle oldest unpaid/partially paid customer invoices with the received amount
            double remainingAmount = request.getAmount().doubleValue();
            List<Invoice> unpaidInvoices = invoiceRepository.findByCustomerAndUser(customer, user)
                    .stream()
                    .filter(inv -> inv.getBalanceAmount() != null && inv.getBalanceAmount() > 0)
                    .sorted((a, b) -> a.getInvoiceDate().compareTo(b.getInvoiceDate()))
                    .collect(Collectors.toList());

            log.info("[AUDIT-PAYMENT-IN] [User: {}] Customer: {} has {} unpaid/partially paid invoice(s). Starting auto-settlement with ₹{}", 
                    userTag, customer.getCustomerName(), unpaidInvoices.size(), remainingAmount);

            for (Invoice inv : unpaidInvoices) {
                if (remainingAmount <= 0) break;
                double due = inv.getBalanceAmount();
                if (remainingAmount >= due) {
                    inv.setPaidAmount(inv.getPaidAmount() + due);
                    inv.setBalanceAmount(0.0);
                    inv.setStatus("Paid");
                    remainingAmount -= due;
                    log.info("[AUDIT-PAYMENT-SETTLED] [User: {}] Invoice: {} fully settled (paid ₹{}). Remaining credit: ₹{}", 
                            userTag, inv.getInvoiceNumber(), due, remainingAmount);
                } else {
                    inv.setPaidAmount(inv.getPaidAmount() + remainingAmount);
                    inv.setBalanceAmount(due - remainingAmount);
                    inv.setStatus("Partially Paid");
                    log.info("[AUDIT-PAYMENT-PARTIAL] [User: {}] Invoice: {} partially paid with ₹{}. New balance: ₹{}", 
                            userTag, inv.getInvoiceNumber(), remainingAmount, inv.getBalanceAmount());
                    remainingAmount = 0.0;
                }
                invoiceRepository.save(inv);
            }

        } else if ("PAYMENT_OUT".equalsIgnoreCase(type)) {
            if (request.getSupplierId() == null) {
                log.warn("[AUDIT-PAYMENT-FAIL] [User: {}] Supplier ID is null for PAYMENT_OUT", userTag);
                throw new IllegalArgumentException("Supplier is required for Payment Out (सप्लायर पेमेंट)");
            }
            supplier = supplierRepository.findByIdAndUser(request.getSupplierId(), user)
                    .orElseThrow(() -> {
                        log.warn("[AUDIT-PAYMENT-FAIL] [User: {}] Supplier not found with ID: {}", userTag, request.getSupplierId());
                        return new RuntimeException("Supplier not found");
                    });

            // Decrease supplier balanceDue
            double currentDue = supplier.getBalanceDue() != null ? supplier.getBalanceDue() : 0.0;
            double paymentAmount = request.getAmount().doubleValue();
            supplier.setBalanceDue(Math.max(0.0, currentDue - paymentAmount));
            supplierRepository.save(supplier);
            log.info("[AUDIT-PAYMENT-OUT] [User: {}] Paid ₹{} to Supplier: {}. Updated Supplier balance due: ₹{}", 
                    userTag, paymentAmount, supplier.getSupplierName(), supplier.getBalanceDue());
        } else {
            log.warn("[AUDIT-PAYMENT-FAIL] [User: {}] Invalid payment type requested: {}", userTag, type);
            throw new IllegalArgumentException("Invalid payment type: " + type);
        }

        PaymentTransaction transaction = new PaymentTransaction();
        transaction.setTransactionNumber(txnNumber);
        transaction.setType(type.toUpperCase());
        transaction.setCustomer(customer);
        transaction.setSupplier(supplier);
        transaction.setAmount(request.getAmount());
        transaction.setPaymentDate(request.getPaymentDate() != null ? request.getPaymentDate() : LocalDate.now());
        transaction.setPaymentMode(request.getPaymentMode() != null ? request.getPaymentMode() : "CASH");
        transaction.setReferenceNumber(request.getReferenceNumber());
        transaction.setNotes(request.getNotes());
        transaction.setUser(user);

        PaymentTransaction saved = paymentTransactionRepository.save(transaction);
        String party = customer != null ? customer.getCustomerName() : (supplier != null ? supplier.getSupplierName() : "N/A");
        auditLogService.record(user, saved.getType(), saved.getTransactionNumber(), "SUCCESS",
                String.format("Payment %s: ₹%s via %s | Party: %s | Ref: %s",
                        saved.getType(), saved.getAmount(), saved.getPaymentMode(), party, saved.getReferenceNumber() != null ? saved.getReferenceNumber() : "-"));
        log.info("[AUDIT-PAYMENT-SUCCESS] [Mobile: {}] Payment txn recorded successfully: Txn#={}, Type={}, Amount=₹{}", 
                userTag, saved.getTransactionNumber(), saved.getType(), saved.getAmount());
        return mapToResponse(saved);
    }

    public List<PaymentResponse> getAllPayments(User user, String type) {
        List<PaymentTransaction> list;
        if (type != null && !type.isBlank()) {
            list = paymentTransactionRepository.findByUserAndTypeOrderByPaymentDateDesc(user, type.toUpperCase());
        } else {
            list = paymentTransactionRepository.findByUserOrderByPaymentDateDesc(user);
        }
        return list.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private PaymentResponse mapToResponse(PaymentTransaction txn) {
        Long partyId = null;
        String partyName = "N/A";
        String partyPhone = "";

        if (txn.getCustomer() != null) {
            partyId = txn.getCustomer().getId();
            partyName = txn.getCustomer().getCustomerName();
            partyPhone = txn.getCustomer().getMobile();
        } else if (txn.getSupplier() != null) {
            partyId = txn.getSupplier().getId();
            partyName = txn.getSupplier().getSupplierName();
            partyPhone = txn.getSupplier().getMobile();
        }

        PaymentResponse res = new PaymentResponse();
        res.setId(txn.getId());
        res.setTransactionNumber(txn.getTransactionNumber());
        res.setType(txn.getType());
        res.setPartyId(partyId);
        res.setPartyName(partyName);
        res.setPartyPhone(partyPhone);
        res.setAmount(txn.getAmount());
        res.setPaymentDate(txn.getPaymentDate());
        res.setPaymentMode(txn.getPaymentMode());
        res.setReferenceNumber(txn.getReferenceNumber());
        res.setNotes(txn.getNotes());
        return res;
    }
}
