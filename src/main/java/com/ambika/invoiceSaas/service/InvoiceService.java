package com.ambika.invoiceSaas.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.ambika.invoiceSaas.entity.*;
import com.ambika.invoiceSaas.repository.*;
import com.ambika.invoiceSaas.request.InvoiceItemRequest;
import com.ambika.invoiceSaas.request.InvoiceRequest;
import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.response.InvoiceItemResponse;
import com.ambika.invoiceSaas.response.InvoiceResponse;
import com.ambika.invoiceSaas.security.SecurityContextUtil;
import com.ambika.invoiceSaas.util.ResponseUtil;

@Service
public class InvoiceService {

    private static final Logger logger = LoggerFactory.getLogger(InvoiceService.class);

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private CreditNoteRepository creditNoteRepository;

    @Autowired
    private SubscriptionService subscriptionService;

    @Autowired
    private SecurityContextUtil securityContextUtil;

    @Autowired
    private AuditLogService auditLogService;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public ApiResponse<InvoiceResponse> createInvoice(InvoiceRequest request) {
        User user = securityContextUtil.getLoggedInUser();
        String userTag = user != null ? (user.getMobileNumber() != null ? user.getMobileNumber() : user.getEmail()) : "anonymous";
        logger.info("[AUDIT-INVOICE-CREATE] [Mobile: {}] Creating new invoice for customer ID: {}", userTag, request.getCustomerId());

        if (user != null && companyRepository.findByUser(user).isEmpty()) {
            return ResponseUtil.badRequest("Cannot generate invoice: Business Profile is not configured yet. Please complete your Company Setup first.");
        }

        if (user != null) {
            try {
                subscriptionService.validateCanCreateInvoice(user);
            } catch (Exception subEx) {
                return ResponseUtil.badRequest(subEx.getMessage());
            }
        }

        try {
            Optional<Customer> customerOpt = user != null 
                    ? customerRepository.findByIdAndUser(request.getCustomerId(), user)
                    : customerRepository.findById(request.getCustomerId());

            if (customerOpt.isEmpty()) {
                return ResponseUtil.notFound("Customer not found with ID: " + request.getCustomerId());
            }

            Customer customer = customerOpt.get();

            String invNumber = request.getInvoiceNumber();
            if (invNumber == null || invNumber.trim().isEmpty()) {
                long count = user != null ? invoiceRepository.countByUser(user) + 1 : invoiceRepository.count() + 1;
                invNumber = String.format("INV-%d-%04d", LocalDate.now().getYear(), count);

                // Collision guard: if number already taken for this user, increment until free
                int attempts = 0;
                while (user != null && invoiceRepository.existsByInvoiceNumberAndUser(invNumber, user) && attempts < 100) {
                    count++;
                    attempts++;
                    invNumber = String.format("INV-%d-%04d", LocalDate.now().getYear(), count);
                }
            }

            Invoice invoice = new Invoice();
            invoice.setUser(user);
            invoice.setInvoiceNumber(invNumber);
            invoice.setCustomer(customer);
            invoice.setInvoiceDate(request.getInvoiceDate());
            invoice.setDueDate(request.getDueDate());
            invoice.setNotes(request.getNotes());

            double calculatedSubTotal = 0.0;
            double calculatedTaxTotal = 0.0;

            if (request.getItems() != null && !request.getItems().isEmpty()) {
                for (InvoiceItemRequest itemReq : request.getItems()) {
                    InvoiceItem item = new InvoiceItem();
                    item.setDescription(itemReq.getDescription() != null ? itemReq.getDescription() : "Product/Service item");
                    item.setQuantity(itemReq.getQuantity() != null && itemReq.getQuantity() > 0 ? itemReq.getQuantity() : 1);
                    item.setUnitPrice(itemReq.getUnitPrice() != null ? itemReq.getUnitPrice() : 0.0);
                    item.setGstPercentage(itemReq.getGstPercentage() != null ? itemReq.getGstPercentage() : 0.0);

                    if (itemReq.getProductId() != null) {
                        productRepository.findById(itemReq.getProductId()).ifPresent(prod -> {
                            item.setProduct(prod);
                            // Auto-deduct stock if tracked
                            if (prod.getCurrentStock() != null) {
                                int newStock = prod.getCurrentStock() - item.getQuantity();
                                prod.setCurrentStock(Math.max(0, newStock));
                                productRepository.save(prod);
                                logger.info("Stock deducted for product {}: new stock = {}", prod.getProductName(), prod.getCurrentStock());
                            }
                        });
                    }

                    double lineBase = item.getQuantity() * item.getUnitPrice();
                    double lineTax = lineBase * (item.getGstPercentage() / 100.0);
                    double lineTotal = lineBase + lineTax;

                    item.setTaxAmount(lineTax);
                    item.setTotalAmount(lineTotal);

                    invoice.addItem(item);

                    calculatedSubTotal += lineBase;
                    calculatedTaxTotal += lineTax;
                }
            }

            invoice.setSubTotal(calculatedSubTotal);
            invoice.setTaxAmount(calculatedTaxTotal);
            double discount = request.getDiscountAmount() != null ? request.getDiscountAmount() : 0.0;
            invoice.setDiscountAmount(discount);

            double grandTotal = Math.max(0.0, (calculatedSubTotal + calculatedTaxTotal) - discount);
            invoice.setTotalAmount(grandTotal);

            double paid = request.getPaidAmount() != null ? request.getPaidAmount() : 0.0;
            invoice.setPaidAmount(paid);
            invoice.setBalanceAmount(Math.max(0.0, grandTotal - paid));

            if (invoice.getBalanceAmount() <= 0.01 && grandTotal > 0) {
                invoice.setStatus("Paid");
            } else if (invoice.getPaidAmount() > 0) {
                invoice.setStatus("Partial");
            } else {
                invoice.setStatus("Unpaid");
            }

            Invoice saved = invoiceRepository.save(invoice);
            String custName = saved.getCustomer() != null ? saved.getCustomer().getCustomerName() : "Cash Customer";
            auditLogService.record(user, "INVOICE_CREATE", saved.getInvoiceNumber(), "SUCCESS",
                    String.format("Created invoice %s for %s | Total: ₹%.2f | Paid: ₹%.2f | Bal: ₹%.2f",
                            saved.getInvoiceNumber(), custName, saved.getTotalAmount(), saved.getPaidAmount(), saved.getBalanceAmount()));
            return ResponseUtil.created("Invoice created successfully", mapToResponse(saved));

        } catch (Exception e) {
            logger.error("Error creating invoice: {}", e.getMessage(), e);
            throw new RuntimeException("Invoice creation failed: " + e.getMessage(), e);
        }
    }

    public ApiResponse<List<InvoiceResponse>> getAllInvoices() {
        User user = securityContextUtil.getLoggedInUser();
        logger.info("Fetching all invoices for user: {}", user != null ? user.getEmail() : "all");

        try {
            List<Invoice> invoices = user != null ? invoiceRepository.findByUser(user) : invoiceRepository.findAll();
            List<InvoiceResponse> responses = invoices.stream().map(this::mapToResponse).collect(Collectors.toList());
            return ResponseUtil.success("Invoices retrieved successfully", responses);
        } catch (Exception e) {
            logger.error("Error fetching invoices: {}", e.getMessage(), e);
            return ResponseUtil.serverError("Failed to fetch invoices");
        }
    }

    public ApiResponse<InvoiceResponse> getInvoiceById(Long id) {
        User user = securityContextUtil.getLoggedInUser();
        Optional<Invoice> invOpt = user != null ? invoiceRepository.findByIdAndUser(id, user) : invoiceRepository.findById(id);

        if (invOpt.isEmpty()) {
            return ResponseUtil.notFound("Invoice not found with ID: " + id);
        }
        return ResponseUtil.success("Invoice details retrieved", mapToResponse(invOpt.get()));
    }

    public ApiResponse<Void> updateStatus(Long id, String status) {
        User user = securityContextUtil.getLoggedInUser();
        Optional<Invoice> invOpt = user != null ? invoiceRepository.findByIdAndUser(id, user) : invoiceRepository.findById(id);

        if (invOpt.isEmpty()) {
            return ResponseUtil.notFound("Invoice not found with ID: " + id);
        }

        Invoice invoice = invOpt.get();
        invoice.setStatus(status);
        if ("Paid".equalsIgnoreCase(status)) {
            invoice.setPaidAmount(invoice.getTotalAmount());
            invoice.setBalanceAmount(0.0);
        }
        invoiceRepository.save(invoice);
        return ResponseUtil.success("Invoice status updated", null);
    }

    @Transactional
    public ApiResponse<Void> deleteInvoice(Long id) {
        User user = securityContextUtil.getLoggedInUser();
        Optional<Invoice> invOpt = user != null ? invoiceRepository.findByIdAndUser(id, user) : invoiceRepository.findById(id);

        if (invOpt.isEmpty()) {
            return ResponseUtil.notFound("Invoice not found with ID: " + id);
        }

        Invoice invoice = invOpt.get();

        // If this invoice has associated sales returns / credit notes, clean them up or reverse their returns
        List<CreditNote> creditNotes = creditNoteRepository.findByInvoiceId(invoice.getId());
        if (creditNotes != null && !creditNotes.isEmpty()) {
            for (CreditNote cn : creditNotes) {
                if (cn.getItems() != null) {
                    for (CreditNoteItem cnItem : cn.getItems()) {
                        if (cnItem.getProduct() != null && cnItem.getProduct().getCurrentStock() != null) {
                            Product p = cnItem.getProduct();
                            // Subtract back the stock that was restored during credit note creation
                            p.setCurrentStock(Math.max(0, p.getCurrentStock() - cnItem.getReturnQuantity()));
                            productRepository.save(p);
                            logger.info("Reverted credit note return stock for product {} upon parent invoice deletion", p.getProductName());
                        }
                    }
                }
            }
            creditNoteRepository.deleteAll(creditNotes);
            logger.info("Deleted {} associated credit note(s) for invoice {}", creditNotes.size(), invoice.getInvoiceNumber());
        }

        // Restore product stock upon invoice deletion
        if (invoice.getItems() != null) {
            for (InvoiceItem item : invoice.getItems()) {
                if (item.getProduct() != null && item.getProduct().getCurrentStock() != null) {
                    Product prod = item.getProduct();
                    prod.setCurrentStock(prod.getCurrentStock() + item.getQuantity());
                    productRepository.save(prod);
                    logger.info("Stock restored for product {} upon invoice deletion: new stock = {}", prod.getProductName(), prod.getCurrentStock());
                }
            }
        }

        String invNo = invoice.getInvoiceNumber();
        Double total = invoice.getTotalAmount();
        invoiceRepository.delete(invoice);
        auditLogService.record(user, "INVOICE_DELETE", invNo, "SUCCESS",
                String.format("Deleted invoice %s (Total: ₹%.2f) and restored stock to inventory", invNo, total != null ? total : 0.0));
        return ResponseUtil.success("Invoice deleted and inventory restored successfully", null);
    }

    public InvoiceResponse mapToResponse(Invoice saved) {
        InvoiceResponse res = new InvoiceResponse();
        res.setId(String.valueOf(saved.getId()));
        res.setInvoiceNumber(saved.getInvoiceNumber());
        if (saved.getCustomer() != null) {
            res.setCustomerId(saved.getCustomer().getId());
            res.setCustomerName(saved.getCustomer().getCustomerName());
            res.setCustomerEmail(saved.getCustomer().getEmail());
            res.setCustomerMobile(saved.getCustomer().getMobile());
            res.setCustomerGst(saved.getCustomer().getGstNumber());
        }
        res.setInvoiceDate(saved.getInvoiceDate());
        res.setDueDate(saved.getDueDate());
        res.setSubTotal(saved.getSubTotal());
        res.setTaxAmount(saved.getTaxAmount());
        res.setDiscountAmount(saved.getDiscountAmount());
        res.setTotalAmount(saved.getTotalAmount());
        res.setPaidAmount(saved.getPaidAmount());
        res.setBalanceAmount(saved.getBalanceAmount());
        res.setStatus(saved.getStatus());
        res.setNotes(saved.getNotes());

        if (saved.getItems() != null) {
            List<InvoiceItemResponse> itemResponses = saved.getItems().stream().map(it -> {
                InvoiceItemResponse itemRes = new InvoiceItemResponse();
                itemRes.setId(it.getId());
                if (it.getProduct() != null) {
                    itemRes.setProductId(it.getProduct().getId());
                    itemRes.setProductName(it.getProduct().getProductName());
                }
                itemRes.setDescription(it.getDescription());
                itemRes.setQuantity(it.getQuantity());
                itemRes.setUnitPrice(it.getUnitPrice());
                itemRes.setGstPercentage(it.getGstPercentage());
                itemRes.setTaxAmount(it.getTaxAmount());
                itemRes.setTotalAmount(it.getTotalAmount());
                return itemRes;
            }).collect(Collectors.toList());
            res.setItems(itemResponses);
        }

        return res;
    }
}
