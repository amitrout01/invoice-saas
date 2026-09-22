package com.ambika.invoiceSaas.service;

import com.ambika.invoiceSaas.constant.StatusResponse;
import com.ambika.invoiceSaas.entity.Customer;
import com.ambika.invoiceSaas.repository.CustomerRepository;
import com.ambika.invoiceSaas.request.CustomerRequest;
import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.response.CustomerResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CustomerService {

    private static final Logger logger = LoggerFactory.getLogger(CustomerService.class);

    @Autowired
    private CustomerRepository customerRepository;

    public ApiResponse<CustomerResponse> createCustomer(CustomerRequest request) {
        logger.info("Creating new customer with email: {}", request.getEmail());
        ApiResponse<CustomerResponse> response = new ApiResponse<>();

        try {
            Customer customer = new Customer();
            customer.setCustomerName(request.getCustomerName());
            customer.setEmail(request.getEmail());
            customer.setMobile(request.getMobile());
            customer.setGstNumber(request.getGstNumber());
            customer.setPanNumber(request.getPanNumber());
            customer.setCustomerType(request.getCustomerType());
            customer.setPaymentDays(request.getPaymentDays());
            customer.setCreditLimit(request.getCreditLimit());

            customer.setBillingAddress1(request.getBillingAddress1());
            customer.setBillingAddress2(request.getBillingAddress2());
            customer.setBillingCity(request.getBillingCity());
            customer.setBillingState(request.getBillingState());
            customer.setBillingPin(request.getBillingPin());
            customer.setBillingCountry(request.getBillingCountry());

            customer.setShippingAddress1(request.getShippingAddress1());
            customer.setShippingAddress2(request.getShippingAddress2());
            customer.setShippingCity(request.getShippingCity());
            customer.setShippingState(request.getShippingState());
            customer.setShippingPin(request.getShippingPin());
            customer.setShippingCountry(request.getShippingCountry());

            customer.setContactPerson(request.getContactPerson());
            customer.setDesignation(request.getDesignation());
            customer.setLandline(request.getLandline());
            customer.setWebsite(request.getWebsite());
            customer.setNotes(request.getNotes());
            
            customer.setStatus("Active");

            Customer saved = customerRepository.save(customer);

            if (saved.getId() != null) {
                logger.info("Customer created successfully with ID: {}", saved.getId());
                
                CustomerResponse customerResponse = new CustomerResponse();
                customerResponse.setId(String.valueOf(saved.getId()));
                customerResponse.setCustomerName(saved.getCustomerName());
                customerResponse.setEmail(saved.getEmail());
                customerResponse.setMobile(saved.getMobile());
                customerResponse.setGstNumber(saved.getGstNumber());
                customerResponse.setPanNumber(saved.getPanNumber());
                customerResponse.setCustomerType(saved.getCustomerType());
                customerResponse.setStatus(saved.getStatus());
                customerResponse.setCity(saved.getBillingCity());

                response.setStatus(StatusResponse.STATUS_201);
                response.setSuccess(StatusResponse.SUCCESS);
                response.setMessage("Customer created successfully");
                response.setData(customerResponse);
                response.setTimestamp(LocalDateTime.now().toString());
                
                return response;
            }

        } catch (Exception e) {
            logger.error("Error creating customer: {}", e.getMessage(), e);
            response.setStatus(StatusResponse.STATUS_500);
            response.setSuccess(StatusResponse.FAILED);
            response.setMessage("Failed to create customer: " + e.getMessage());
            response.setTimestamp(LocalDateTime.now().toString());
        }

        return response;
    }

    public ApiResponse<List<CustomerResponse>> getAllCustomers() {
        logger.info("Fetching all customers");
        ApiResponse<List<CustomerResponse>> response = new ApiResponse<>();
        
        try {
            List<CustomerResponse> customers = customerRepository.findAll().stream().map(saved -> {
                CustomerResponse customerResponse = new CustomerResponse();
                customerResponse.setId(String.valueOf(saved.getId()));
                customerResponse.setCustomerName(saved.getCustomerName());
                customerResponse.setEmail(saved.getEmail());
                customerResponse.setMobile(saved.getMobile());
                customerResponse.setGstNumber(saved.getGstNumber());
                customerResponse.setPanNumber(saved.getPanNumber());
                customerResponse.setCustomerType(saved.getCustomerType());
                customerResponse.setStatus(saved.getStatus());
                customerResponse.setCity(saved.getBillingCity());
                return customerResponse;
            }).collect(Collectors.toList());
            
            response.setStatus(StatusResponse.STATUS_200);
            response.setSuccess(StatusResponse.SUCCESS);
            response.setMessage("Customers retrieved successfully");
            response.setData(customers);
            response.setTimestamp(LocalDateTime.now().toString());
            
        } catch (Exception e) {
            logger.error("Error fetching customers: {}", e.getMessage(), e);
            response.setStatus(StatusResponse.STATUS_500);
            response.setSuccess(StatusResponse.FAILED);
            response.setMessage("Failed to fetch customers");
            response.setTimestamp(LocalDateTime.now().toString());
        }
        
        return response;
    }
}
