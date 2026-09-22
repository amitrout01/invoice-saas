package com.ambika.invoiceSaas.service;

import com.ambika.invoiceSaas.constant.StatusResponse;
import com.ambika.invoiceSaas.entity.Invoice;
import com.ambika.invoiceSaas.repository.CustomerRepository;
import com.ambika.invoiceSaas.repository.InvoiceRepository;
import com.ambika.invoiceSaas.repository.ProductRepository;
import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.response.DashboardResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DashboardService {

    private static final Logger logger = LoggerFactory.getLogger(DashboardService.class);

    @Autowired
    private CustomerRepository customerRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private InvoiceRepository invoiceRepository;

    public ApiResponse<DashboardResponse> getDashboardMetrics() {
        logger.info("Fetching dashboard metrics");
        ApiResponse<DashboardResponse> response = new ApiResponse<>();

        try {
            long totalCustomers = customerRepository.count();
            long totalProducts = productRepository.count();
            long totalInvoices = invoiceRepository.count();
            
            List<Invoice> invoices = invoiceRepository.findAll();
            double totalRevenue = invoices.stream()
                    .mapToDouble(Invoice::getPaidAmount)
                    .sum();
                    
            DashboardResponse dashboardResponse = new DashboardResponse(totalCustomers, totalProducts, totalInvoices, totalRevenue);

            response.setStatus(StatusResponse.STATUS_200);
            response.setSuccess(StatusResponse.SUCCESS);
            response.setMessage("Dashboard metrics retrieved successfully");
            response.setData(dashboardResponse);
            response.setTimestamp(LocalDateTime.now().toString());
            
        } catch (Exception e) {
            logger.error("Error fetching dashboard metrics: {}", e.getMessage(), e);
            response.setStatus(StatusResponse.STATUS_500);
            response.setSuccess(StatusResponse.FAILED);
            response.setMessage("Failed to fetch dashboard metrics");
            response.setTimestamp(LocalDateTime.now().toString());
        }

        return response;
    }
}
