package com.ambika.invoiceSaas.service;

import com.ambika.invoiceSaas.entity.*;
import com.ambika.invoiceSaas.repository.*;
import com.ambika.invoiceSaas.request.CreditNoteItemRequest;
import com.ambika.invoiceSaas.request.CreditNoteRequest;
import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.response.CreditNoteItemResponse;
import com.ambika.invoiceSaas.response.CreditNoteResponse;
import com.ambika.invoiceSaas.security.SecurityContextUtil;
import com.ambika.invoiceSaas.util.ResponseUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CreditNoteService {

    private static final Logger logger = LoggerFactory.getLogger(CreditNoteService.class);

    @Autowired
    private CreditNoteRepository creditNoteRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private SecurityContextUtil securityContextUtil;

    @Autowired
    private AuditLogService auditLogService;

    @Transactional
    public ApiResponse<CreditNoteResponse> createCreditNote(CreditNoteRequest request) {
        User user = securityContextUtil.getLoggedInUser();
        logger.info("Processing return / credit note for invoice id: {} by user: {}", request.getInvoiceId(), user != null ? user.getEmail() : "anonymous");

        Optional<Invoice> invoiceOpt = user != null 
                ? invoiceRepository.findByIdAndUser(request.getInvoiceId(), user) 
                : invoiceRepository.findById(request.getInvoiceId());

        if (invoiceOpt.isEmpty()) {
            return ResponseUtil.notFound("Original Invoice not found with id: " + request.getInvoiceId());
        }

        Invoice invoice = invoiceOpt.get();
        Customer customer = invoice.getCustomer();

        if (request.getItems() == null || request.getItems().isEmpty()) {
            return ResponseUtil.badRequest("At least one line item must be selected for return.");
        }

        // Map original items by ID
        Map<Long, InvoiceItem> originalItemsMap = invoice.getItems().stream()
                .collect(Collectors.toMap(InvoiceItem::getId, item -> item));

        long count = user != null ? creditNoteRepository.countByUser(user) + 1 : creditNoteRepository.count() + 1;
        String cnNumber = String.format("CN-%d-%04d", LocalDate.now().getYear(), count);

        // Collision guard: if number already taken for this user, increment until free
        int attempts = 0;
        while (user != null && creditNoteRepository.existsByCreditNoteNumberAndUser(cnNumber, user) && attempts < 100) {
            count++;
            attempts++;
            cnNumber = String.format("CN-%d-%04d", LocalDate.now().getYear(), count);
        }

        CreditNote creditNote = new CreditNote();
        creditNote.setUser(user);
        creditNote.setCreditNoteNumber(cnNumber);
        creditNote.setInvoice(invoice);
        creditNote.setCustomer(customer);
        creditNote.setReturnDate(request.getReturnDate() != null ? request.getReturnDate() : LocalDate.now());
        creditNote.setReason(request.getReason() != null ? request.getReason() : "Customer Return");
        creditNote.setRefundType(request.getRefundType() != null ? request.getRefundType() : "CASH");
        creditNote.setStatus("Issued");

        double totalRefundAmount = 0.0;
        int totalOriginalItemsCount = invoice.getItems().stream().mapToInt(InvoiceItem::getQuantity).sum();
        int totalReturnedCount = 0;

        for (CreditNoteItemRequest itemReq : request.getItems()) {
            InvoiceItem originalItem = originalItemsMap.get(itemReq.getInvoiceItemId());
            if (originalItem == null) {
                return ResponseUtil.badRequest("Invalid invoice item ID: " + itemReq.getInvoiceItemId());
            }

            int returnQty = itemReq.getReturnQuantity();
            if (returnQty <= 0 || returnQty > originalItem.getQuantity()) {
                return ResponseUtil.badRequest("Return quantity (" + returnQty + ") exceeds original invoiced quantity (" + originalItem.getQuantity() + ") for item: " + originalItem.getDescription());
            }

            CreditNoteItem cnItem = new CreditNoteItem();
            cnItem.setProduct(originalItem.getProduct());
            cnItem.setDescription(originalItem.getDescription());
            cnItem.setReturnQuantity(returnQty);
            cnItem.setUnitPrice(originalItem.getUnitPrice());
            cnItem.setGstPercentage(originalItem.getGstPercentage());

            double lineBase = returnQty * originalItem.getUnitPrice();
            double lineTax = lineBase * (originalItem.getGstPercentage() / 100.0);
            double lineTotal = lineBase + lineTax;

            cnItem.setTaxAmount(lineTax);
            cnItem.setTotalAmount(lineTotal);

            creditNote.addItem(cnItem);

            totalRefundAmount += lineTotal;
            totalReturnedCount += returnQty;

            // 1. Restore stock to product inventory
            if (originalItem.getProduct() != null) {
                Product prod = originalItem.getProduct();
                if (prod.getCurrentStock() != null) {
                    prod.setCurrentStock(prod.getCurrentStock() + returnQty);
                    productRepository.save(prod);
                    logger.info("Restored stock for product {} by {}: new stock = {}", prod.getProductName(), returnQty, prod.getCurrentStock());
                }
            }
        }

        creditNote.setRefundAmount(totalRefundAmount);

        // 2. Accounting Adjustment: Deduct from Invoice Balance
        double currentBalance = invoice.getBalanceAmount() != null ? invoice.getBalanceAmount() : 0.0;
        if (currentBalance > 0) {
            double deductedFromBalance = Math.min(currentBalance, totalRefundAmount);
            double newBalance = Math.max(0.0, currentBalance - deductedFromBalance);
            invoice.setBalanceAmount(newBalance);
            logger.info("Invoice #{} balance reduced by ₹{}: new balance = ₹{}", invoice.getInvoiceNumber(), deductedFromBalance, newBalance);
        }

        // If Store Credit, add refund to customer credit
        if ("STORE_CREDIT".equalsIgnoreCase(request.getRefundType())) {
            double currentStoreCredit = customer.getStoreCredit();
            customer.setStoreCredit(currentStoreCredit + totalRefundAmount);
            customerRepository.save(customer);
            logger.info("Added store credit of ₹{} to customer {}: total credit = ₹{}", totalRefundAmount, customer.getCustomerName(), customer.getStoreCredit());
        }

        // 3. Update original invoice status
        if (totalReturnedCount >= totalOriginalItemsCount) {
            invoice.setStatus("Returned");
            invoice.setBalanceAmount(0.0);
        } else {
            invoice.setStatus(invoice.getBalanceAmount() <= 0.01 ? "Paid" : "Partial Return");
        }
        invoiceRepository.save(invoice);

        CreditNote saved = creditNoteRepository.save(creditNote);
        auditLogService.record(user, "SALES_RETURN", saved.getCreditNoteNumber(), "SUCCESS",
                String.format("Sales return for %s | Return Amt: ₹%.2f | Refund: %s | Customer: %s",
                        invoice.getInvoiceNumber(), saved.getRefundAmount(), saved.getRefundType(), customer.getCustomerName()));
        return ResponseUtil.created("Credit Note " + saved.getCreditNoteNumber() + " issued successfully", mapToResponse(saved));
    }

    public ApiResponse<List<CreditNoteResponse>> getAllCreditNotes() {
        User user = securityContextUtil.getLoggedInUser();
        List<CreditNote> list = user != null ? creditNoteRepository.findByUser(user) : creditNoteRepository.findAll();
        List<CreditNoteResponse> responses = list.stream().map(this::mapToResponse).collect(Collectors.toList());
        return ResponseUtil.success("Credit notes retrieved", responses);
    }

    public ApiResponse<CreditNoteResponse> getCreditNoteById(Long id) {
        User user = securityContextUtil.getLoggedInUser();
        Optional<CreditNote> opt = user != null ? creditNoteRepository.findByIdAndUser(id, user) : creditNoteRepository.findById(id);
        if (opt.isEmpty()) {
            return ResponseUtil.notFound("Credit note not found with ID: " + id);
        }
        return ResponseUtil.success("Credit note details", mapToResponse(opt.get()));
    }

    public CreditNoteResponse mapToResponse(CreditNote cn) {
        CreditNoteResponse res = new CreditNoteResponse();
        res.setId(cn.getId());
        res.setCreditNoteNumber(cn.getCreditNoteNumber());
        if (cn.getInvoice() != null) {
            res.setInvoiceId(cn.getInvoice().getId());
            res.setInvoiceNumber(cn.getInvoice().getInvoiceNumber());
        }
        if (cn.getCustomer() != null) {
            res.setCustomerId(cn.getCustomer().getId());
            res.setCustomerName(cn.getCustomer().getCustomerName());
        }
        res.setReturnDate(cn.getReturnDate());
        res.setReason(cn.getReason());
        res.setRefundType(cn.getRefundType());
        res.setRefundAmount(cn.getRefundAmount());
        res.setStatus(cn.getStatus());

        if (cn.getItems() != null) {
            List<CreditNoteItemResponse> itemResponses = cn.getItems().stream().map(it -> {
                CreditNoteItemResponse r = new CreditNoteItemResponse();
                r.setId(it.getId());
                if (it.getProduct() != null) {
                    r.setProductId(it.getProduct().getId());
                    r.setProductName(it.getProduct().getProductName());
                }
                r.setDescription(it.getDescription());
                r.setReturnQuantity(it.getReturnQuantity());
                r.setUnitPrice(it.getUnitPrice());
                r.setGstPercentage(it.getGstPercentage());
                r.setTaxAmount(it.getTaxAmount());
                r.setTotalAmount(it.getTotalAmount());
                return r;
            }).collect(Collectors.toList());
            res.setItems(itemResponses);
        }
        return res;
    }
}
