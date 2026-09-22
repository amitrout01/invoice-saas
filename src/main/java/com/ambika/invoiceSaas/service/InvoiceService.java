package com.ambika.invoiceSaas.service;

import com.ambika.invoiceSaas.constant.StatusResponse;
import com.ambika.invoiceSaas.entity.Customer;
import com.ambika.invoiceSaas.entity.Invoice;
import com.ambika.invoiceSaas.repository.CustomerRepository;
import com.ambika.invoiceSaas.repository.InvoiceRepository;
import com.ambika.invoiceSaas.request.InvoiceRequest;
import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.response.InvoiceResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class InvoiceService {

    private static final Logger logger = LoggerFactory.getLogger(InvoiceService.class);

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private CustomerRepository customerRepository;

    public ApiResponse<InvoiceResponse> createInvoice(InvoiceRequest request) {
        logger.info("Creating new invoice: {}", request.getInvoiceNumber());
        ApiResponse<InvoiceResponse> response = new ApiResponse<>();

        try {
            Optional<Customer> customerOpt = customerRepository.findById(request.getCustomerId());
            if (customerOpt.isEmpty()) {
                logger.warn("Customer not found with ID: {}", request.getCustomerId());
                response.setStatus(StatusResponse.STATUS_404);
                response.setSuccess(StatusResponse.FAILED);
                response.setMessage("Customer not found");
                response.setTimestamp(LocalDateTime.now().toString());
                return response;
            }

            Customer customer = customerOpt.get();

            Invoice invoice = new Invoice();
            invoice.setInvoiceNumber(request.getInvoiceNumber());
            invoice.setCustomer(customer);
            invoice.setInvoiceDate(request.getInvoiceDate());
            invoice.setDueDate(request.getDueDate());
            invoice.setTotalAmount(request.getTotalAmount());
            
            Double paid = request.getPaidAmount() != null ? request.getPaidAmount() : 0.0;
            invoice.setPaidAmount(paid);
            invoice.setBalanceAmount(request.getTotalAmount() - paid);
            
            if (invoice.getBalanceAmount() <= 0) {
                invoice.setStatus("Paid");
            } else if (invoice.getPaidAmount() > 0) {
                invoice.setStatus("Partial");
            } else {
                invoice.setStatus("Unpaid");
            }

            Invoice saved = invoiceRepository.save(invoice);

            if (saved.getId() != null) {
                logger.info("Invoice created successfully with ID: {}", saved.getId());
                
                InvoiceResponse invoiceResponse = new InvoiceResponse();
                invoiceResponse.setId(String.valueOf(saved.getId()));
                invoiceResponse.setInvoiceNumber(saved.getInvoiceNumber());
                invoiceResponse.setCustomerName(saved.getCustomer().getCustomerName());
                invoiceResponse.setInvoiceDate(saved.getInvoiceDate());
                invoiceResponse.setDueDate(saved.getDueDate());
                invoiceResponse.setTotalAmount(saved.getTotalAmount());
                invoiceResponse.setPaidAmount(saved.getPaidAmount());
                invoiceResponse.setBalanceAmount(saved.getBalanceAmount());
                invoiceResponse.setStatus(saved.getStatus());

                response.setStatus(StatusResponse.STATUS_201);
                response.setSuccess(StatusResponse.SUCCESS);
                response.setMessage("Invoice created successfully");
                response.setData(invoiceResponse);
                response.setTimestamp(LocalDateTime.now().toString());
                
                return response;
            }

        } catch (Exception e) {
            logger.error("Error creating invoice: {}", e.getMessage(), e);
            response.setStatus(StatusResponse.STATUS_500);
            response.setSuccess(StatusResponse.FAILED);
            response.setMessage("Failed to create invoice: " + e.getMessage());
            response.setTimestamp(LocalDateTime.now().toString());
        }

        return response;
    }

    public ApiResponse<List<InvoiceResponse>> getAllInvoices() {
        logger.info("Fetching all invoices");
        ApiResponse<List<InvoiceResponse>> response = new ApiResponse<>();
        
        try {
            List<InvoiceResponse> invoices = invoiceRepository.findAll().stream().map(saved -> {
                InvoiceResponse invoiceResponse = new InvoiceResponse();
                invoiceResponse.setId(String.valueOf(saved.getId()));
                invoiceResponse.setInvoiceNumber(saved.getInvoiceNumber());
                invoiceResponse.setCustomerName(saved.getCustomer().getCustomerName());
                invoiceResponse.setInvoiceDate(saved.getInvoiceDate());
                invoiceResponse.setDueDate(saved.getDueDate());
                invoiceResponse.setTotalAmount(saved.getTotalAmount());
                invoiceResponse.setPaidAmount(saved.getPaidAmount());
                invoiceResponse.setBalanceAmount(saved.getBalanceAmount());
                invoiceResponse.setStatus(saved.getStatus());
                return invoiceResponse;
            }).collect(Collectors.toList());
            
            response.setStatus(StatusResponse.STATUS_200);
            response.setSuccess(StatusResponse.SUCCESS);
            response.setMessage("Invoices retrieved successfully");
            response.setData(invoices);
            response.setTimestamp(LocalDateTime.now().toString());
            
        } catch (Exception e) {
            logger.error("Error fetching invoices: {}", e.getMessage(), e);
            response.setStatus(StatusResponse.STATUS_500);
            response.setSuccess(StatusResponse.FAILED);
            response.setMessage("Failed to fetch invoices");
            response.setTimestamp(LocalDateTime.now().toString());
        }
        
        return response;
    }
}
