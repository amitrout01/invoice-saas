package com.ambika.invoiceSaas.service;

import com.ambika.invoiceSaas.constant.StatusResponse;
import com.ambika.invoiceSaas.entity.Company;
import com.ambika.invoiceSaas.entity.CreditNote;
import com.ambika.invoiceSaas.entity.Invoice;
import com.ambika.invoiceSaas.entity.Product;
import com.ambika.invoiceSaas.entity.User;
import com.ambika.invoiceSaas.repository.CompanyRepository;
import com.ambika.invoiceSaas.repository.CreditNoteRepository;
import com.ambika.invoiceSaas.repository.CustomerRepository;
import com.ambika.invoiceSaas.repository.InvoiceRepository;
import com.ambika.invoiceSaas.repository.ProductRepository;
import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.response.DashboardResponse;
import com.ambika.invoiceSaas.security.SecurityContextUtil;
import com.ambika.invoiceSaas.util.ResponseUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DashboardService {

    private static final Logger logger = LoggerFactory.getLogger(DashboardService.class);

    @Autowired
    private CustomerRepository customerRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private CreditNoteRepository creditNoteRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private SecurityContextUtil securityContextUtil;

    public ApiResponse<DashboardResponse> getDashboardMetrics() {
        User user = securityContextUtil.getLoggedInUser();
        logger.info("Fetching dashboard metrics for user: {}", user != null ? user.getEmail() : "all");

        try {
            long totalCustomers = user != null ? customerRepository.countByUser(user) : customerRepository.count();
            long totalProducts = user != null ? productRepository.countByUser(user) : productRepository.count();
            long totalInvoices = user != null ? invoiceRepository.countByUser(user) : invoiceRepository.count();

            Optional<Company> companyOpt = user != null ? companyRepository.findByUser(user) : Optional.empty();
            boolean hasCompany = companyOpt.isPresent();
            String companyName = hasCompany ? companyOpt.get().getCompanyName() : null;
            
            List<Invoice> invoices = user != null ? invoiceRepository.findByUser(user) : invoiceRepository.findAll();
            double grossRevenue = invoices.stream()
                    .mapToDouble(inv -> inv.getPaidAmount() != null ? inv.getPaidAmount() : 0.0)
                    .sum();

            double toCollectAmount = invoices.stream()
                    .filter(inv -> !"Returned".equalsIgnoreCase(inv.getStatus()))
                    .mapToDouble(inv -> inv.getBalanceAmount() != null ? inv.getBalanceAmount() : 0.0)
                    .sum();

            List<Product> products = user != null ? productRepository.findByUser(user) : productRepository.findAll();
            double stockValue = products.stream()
                    .mapToDouble(p -> {
                        int stock = p.getCurrentStock() != null ? p.getCurrentStock() : 0;
                        double price = p.getCostPrice() != null && p.getCostPrice() > 0 ? p.getCostPrice() : (p.getSellingPrice() != null ? p.getSellingPrice() : 0.0);
                        return stock * price;
                    })
                    .sum();

            long lowStockCount = products.stream()
                    .filter(p -> p.getCurrentStock() != null && p.getCurrentStock() <= 5)
                    .count();

            List<CreditNote> creditNotes = user != null ? creditNoteRepository.findByUser(user) : creditNoteRepository.findAll();
            double totalRefunds = creditNotes.stream()
                    .mapToDouble(cn -> cn.getRefundAmount() != null ? cn.getRefundAmount() : 0.0)
                    .sum();

            double netRevenue = Math.max(0.0, grossRevenue - totalRefunds);
                    
            DashboardResponse dashboardResponse = new DashboardResponse(
                    totalCustomers, 
                    totalProducts, 
                    totalInvoices, 
                    grossRevenue, 
                    totalRefunds, 
                    netRevenue,
                    toCollectAmount,
                    stockValue,
                    lowStockCount,
                    hasCompany,
                    companyName
            );
            return ResponseUtil.success("Dashboard metrics retrieved successfully", dashboardResponse);
            
        } catch (Exception e) {
            logger.error("Error fetching dashboard metrics: {}", e.getMessage(), e);
            return ResponseUtil.serverError("Failed to fetch dashboard metrics");
        }
    }
}
