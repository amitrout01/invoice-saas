package com.ambika.invoiceSaas.service;

import com.ambika.invoiceSaas.entity.*;
import com.ambika.invoiceSaas.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class ReportService {

    private static final Logger log = LoggerFactory.getLogger(ReportService.class);

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private PurchaseRepository purchaseRepository;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CreditNoteRepository creditNoteRepository;

    public Map<String, Object> getProfitAndLoss(User user) {
        String userTag = user != null ? (user.getMobileNumber() != null ? user.getMobileNumber() : user.getEmail()) : "system";
        log.info("[AUDIT-REPORT-P&L] [Mobile: {}] Computing Profit & Loss statement", userTag);

        List<Invoice> invoices = invoiceRepository.findByUser(user);
        List<Purchase> purchases = purchaseRepository.findByUser(user);
        List<Expense> expenses = expenseRepository.findByUser(user);
        List<CreditNote> creditNotes = creditNoteRepository.findByUser(user);

        double totalSales = invoices.stream().mapToDouble(i -> i.getTotalAmount() != null ? i.getTotalAmount() : 0.0).sum();
        double totalSalesReturns = creditNotes.stream().mapToDouble(cn -> cn.getRefundAmount() != null ? cn.getRefundAmount() : 0.0).sum();
        double netSales = totalSales - totalSalesReturns;

        double totalPurchases = purchases.stream().mapToDouble(p -> p.getTotalAmount() != null ? p.getTotalAmount() : 0.0).sum();
        double totalExpenses = expenses.stream().mapToDouble(e -> e.getAmount() != null ? e.getAmount().doubleValue() : 0.0).sum();

        double grossProfit = netSales - totalPurchases;
        double netProfit = grossProfit - totalExpenses;

        log.info("[AUDIT-REPORT-P&L-RESULT] [User: {}] Invoices: {} | NetSales: ₹{} | Purchases: ₹{} | Expenses: ₹{} | NetProfit: ₹{}", 
                userTag, invoices.size(), netSales, totalPurchases, totalExpenses, netProfit);

        Map<String, Object> res = new HashMap<>();
        res.put("totalSales", totalSales);
        res.put("totalSalesReturns", totalSalesReturns);
        res.put("netSales", netSales);
        res.put("totalPurchases", totalPurchases);
        res.put("grossProfit", grossProfit);
        res.put("totalExpenses", totalExpenses);
        res.put("netProfit", netProfit);
        return res;
    }

    public List<Map<String, Object>> getGstr1Report(User user) {
        String userTag = user != null ? (user.getMobileNumber() != null ? user.getMobileNumber() : user.getEmail()) : "system";
        log.info("[AUDIT-REPORT-GSTR1] [Mobile: {}] Generating GSTR-1 sales report", userTag);

        List<Invoice> invoices = invoiceRepository.findByUser(user);
        List<Map<String, Object>> list = new ArrayList<>();

        for (Invoice inv : invoices) {
            Map<String, Object> row = new HashMap<>();
            row.put("invoiceNumber", inv.getInvoiceNumber());
            row.put("invoiceDate", inv.getInvoiceDate());
            row.put("customerName", inv.getCustomer() != null ? inv.getCustomer().getCustomerName() : "Cash Customer");
            row.put("customerGst", inv.getCustomer() != null && inv.getCustomer().getGstNumber() != null ? inv.getCustomer().getGstNumber() : "-");
            row.put("invoiceType", (inv.getCustomer() != null && inv.getCustomer().getGstNumber() != null && !inv.getCustomer().getGstNumber().isBlank()) ? "B2B" : "B2C");
            row.put("taxableValue", inv.getSubTotal() != null ? inv.getSubTotal() : 0.0);
            row.put("taxAmount", inv.getTaxAmount() != null ? inv.getTaxAmount() : 0.0);
            row.put("totalAmount", inv.getTotalAmount() != null ? inv.getTotalAmount() : 0.0);
            row.put("status", inv.getStatus());
            list.add(row);
        }
        log.info("[AUDIT-REPORT-GSTR1-RESULT] [User: {}] GSTR-1 generated with {} invoice entries", userTag, list.size());
        return list;
    }

    public List<Map<String, Object>> getLowStockReport(User user) {
        List<Product> products = productRepository.findByUser(user);
        List<Map<String, Object>> lowStock = new ArrayList<>();

        for (Product p : products) {
            int stock = p.getCurrentStock() != null ? p.getCurrentStock() : 0;
            // Alert threshold: default 10 or lower
            if (stock <= 10) {
                Map<String, Object> row = new HashMap<>();
                row.put("id", p.getId());
                row.put("productName", p.getProductName());
                row.put("sku", p.getSku() != null ? p.getSku() : "-");
                row.put("currentStock", stock);
                row.put("sellingPrice", p.getSellingPrice());
                row.put("status", stock <= 0 ? "OUT_OF_STOCK" : "LOW_STOCK");
                lowStock.add(row);
            }
        }
        return lowStock;
    }
}
