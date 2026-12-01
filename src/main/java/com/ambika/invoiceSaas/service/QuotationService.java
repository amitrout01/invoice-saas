package com.ambika.invoiceSaas.service;

import com.ambika.invoiceSaas.entity.*;
import com.ambika.invoiceSaas.repository.CustomerRepository;
import com.ambika.invoiceSaas.repository.ProductRepository;
import com.ambika.invoiceSaas.repository.QuotationRepository;
import com.ambika.invoiceSaas.request.InvoiceItemRequest;
import com.ambika.invoiceSaas.request.InvoiceRequest;
import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.response.InvoiceResponse;
import com.ambika.invoiceSaas.security.SecurityContextUtil;
import com.ambika.invoiceSaas.util.ResponseUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Service
public class QuotationService {

    @Autowired
    private QuotationRepository quotationRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InvoiceService invoiceService;

    @Autowired
    private SecurityContextUtil securityContextUtil;

    public List<Map<String, Object>> getQuotationsForUser() {
        User user = securityContextUtil.getLoggedInUser();
        List<Quotation> list = quotationRepository.findByUserOrderByQuotationDateDesc(user);
        List<Map<String, Object>> results = new ArrayList<>();

        for (Quotation q : list) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", q.getId());
            map.put("quotationNumber", q.getQuotationNumber());
            map.put("customerName", q.getCustomer() != null ? q.getCustomer().getCustomerName() : "N/A");
            map.put("quotationDate", q.getQuotationDate() != null ? q.getQuotationDate().toString() : "");
            map.put("validTillDate", q.getValidTillDate() != null ? q.getValidTillDate().toString() : "");
            map.put("totalAmount", q.getTotalAmount());
            map.put("status", q.getStatus());
            results.add(map);
        }
        return results;
    }

    @Transactional
    public ApiResponse<Map<String, Object>> createQuotation(InvoiceRequest request) {
        User user = securityContextUtil.getLoggedInUser();
        if (request.getCustomerId() == null) {
            return ResponseUtil.badRequest("Party/Customer is required for quotation");
        }

        Optional<Customer> customerOpt = customerRepository.findByIdAndUser(request.getCustomerId(), user);
        if (customerOpt.isEmpty()) {
            return ResponseUtil.notFound("Customer not found");
        }

        Customer customer = customerOpt.get();
        Quotation quotation = new Quotation();
        quotation.setUser(user);
        quotation.setCustomer(customer);
        quotation.setQuotationDate(request.getInvoiceDate() != null ? request.getInvoiceDate() : LocalDate.now());
        quotation.setValidTillDate(request.getDueDate() != null ? request.getDueDate() : LocalDate.now().plusDays(15));
        quotation.setNotes(request.getNotes());
        quotation.setStatus("OPEN");

        // Generate Quotation Number
        long count = quotationRepository.countByUser(user) + 1;
        String qNum = "EST-" + LocalDate.now().getYear() + "-" + String.format("%04d", count);
        quotation.setQuotationNumber(qNum);

        BigDecimal subTotal = BigDecimal.ZERO;
        BigDecimal taxAmount = BigDecimal.ZERO;

        if (request.getItems() != null) {
            for (InvoiceItemRequest itemReq : request.getItems()) {
                Optional<Product> prodOpt = productRepository.findByIdAndUser(itemReq.getProductId(), user);
                if (prodOpt.isPresent()) {
                    Product prod = prodOpt.get();
                    QuotationItem item = new QuotationItem();
                    item.setQuotation(quotation);
                    item.setProduct(prod);
                    item.setQuantity(itemReq.getQuantity() != null ? itemReq.getQuantity() : 1);

                    BigDecimal unitPrice = itemReq.getUnitPrice() != null ? BigDecimal.valueOf(itemReq.getUnitPrice()) : BigDecimal.ZERO;
                    Double gstVal = itemReq.getGstPercentage();
                    if (gstVal == null && prod.getGstPercentage() != null) {
                        gstVal = prod.getGstPercentage();
                    }
                    BigDecimal gstPercentage = gstVal != null ? BigDecimal.valueOf(gstVal) : BigDecimal.ZERO;

                    item.setUnitPrice(unitPrice);
                    item.setTaxPercentage(gstPercentage);

                    BigDecimal itemSub = unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()));
                    BigDecimal itemTax = itemSub.multiply(gstPercentage).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                    BigDecimal itemTot = itemSub.add(itemTax);

                    item.setTaxAmount(itemTax);
                    item.setTotal(itemTot);

                    subTotal = subTotal.add(itemSub);
                    taxAmount = taxAmount.add(itemTax);

                    quotation.addItem(item);
                }
            }
        }

        quotation.setSubTotal(subTotal);
        quotation.setTaxAmount(taxAmount);
        BigDecimal discount = request.getDiscountAmount() != null ? BigDecimal.valueOf(request.getDiscountAmount()) : BigDecimal.ZERO;
        quotation.setDiscountAmount(discount);
        quotation.setTotalAmount(subTotal.add(taxAmount).subtract(discount));

        Quotation saved = quotationRepository.save(quotation);
        Map<String, Object> resp = new HashMap<>();
        resp.put("id", saved.getId());
        resp.put("quotationNumber", saved.getQuotationNumber());
        resp.put("totalAmount", saved.getTotalAmount());
        return ResponseUtil.success("Quotation/Estimate generated successfully!", resp);
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public ApiResponse<InvoiceResponse> convertToInvoice(Long quotationId) {
        User user = securityContextUtil.getLoggedInUser();
        Optional<Quotation> qOpt = quotationRepository.findByIdAndUserWithItems(quotationId, user);
        if (qOpt.isEmpty()) {
            return ResponseUtil.notFound("Quotation not found");
        }

        Quotation q = qOpt.get();
        if ("CONVERTED".equalsIgnoreCase(q.getStatus())) {
            return ResponseUtil.badRequest("Quotation is already converted to an invoice.");
        }

        if (q.getCustomer() == null) {
            return ResponseUtil.badRequest("Quotation does not have an associated customer.");
        }

        InvoiceRequest invReq = new InvoiceRequest();
        invReq.setCustomerId(q.getCustomer().getId());
        invReq.setInvoiceDate(LocalDate.now());
        invReq.setDueDate(LocalDate.now().plusDays(7));
        invReq.setNotes("Generated from Estimate #" + q.getQuotationNumber() + (q.getNotes() != null ? "\n" + q.getNotes() : ""));
        invReq.setDiscountAmount(q.getDiscountAmount() != null ? q.getDiscountAmount().doubleValue() : 0.0);
        invReq.setPaidAmount(0.0);

        List<InvoiceItemRequest> itemRequests = new ArrayList<>();
        if (q.getItems() != null) {
            for (QuotationItem qi : q.getItems()) {
                if (qi.getProduct() != null) {
                    InvoiceItemRequest ir = new InvoiceItemRequest();
                    ir.setProductId(qi.getProduct().getId());
                    ir.setDescription(qi.getProduct().getProductName() != null ? qi.getProduct().getProductName() : "Product Item");
                    ir.setQuantity(qi.getQuantity() != null && qi.getQuantity() > 0 ? qi.getQuantity() : 1);
                    ir.setUnitPrice(qi.getUnitPrice() != null ? qi.getUnitPrice().doubleValue() : 0.0);
                    ir.setGstPercentage(qi.getTaxPercentage() != null ? qi.getTaxPercentage().doubleValue() : 0.0);
                    itemRequests.add(ir);
                }
            }
        }

        if (itemRequests.isEmpty()) {
            return ResponseUtil.badRequest("Cannot convert quotation: No valid items found in this quotation.");
        }

        invReq.setItems(itemRequests);

        ApiResponse<InvoiceResponse> invoiceResp = invoiceService.createInvoice(invReq);
        if (invoiceResp != null && ("true".equalsIgnoreCase(invoiceResp.getSuccess()) || "200".equals(invoiceResp.getStatus()) || "201".equals(invoiceResp.getStatus()))) {
            q.setStatus("CONVERTED");
            quotationRepository.save(q);
        }

        return invoiceResp;
    }
}
