package com.ambika.invoiceSaas.service;

import com.ambika.invoiceSaas.constant.StatusResponse;
import com.ambika.invoiceSaas.entity.Customer;
import com.ambika.invoiceSaas.entity.User;
import com.ambika.invoiceSaas.repository.CustomerRepository;
import com.ambika.invoiceSaas.request.CustomerRequest;
import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.response.CustomerResponse;
import com.ambika.invoiceSaas.security.SecurityContextUtil;
import com.ambika.invoiceSaas.util.ResponseUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CustomerService {

    private static final Logger logger = LoggerFactory.getLogger(CustomerService.class);

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private SecurityContextUtil securityContextUtil;

    public ApiResponse<CustomerResponse> createCustomer(CustomerRequest request) {
        User user = securityContextUtil.getLoggedInUser();
        logger.info("Creating new customer with email: {} for user: {}", request.getEmail(), user != null ? user.getEmail() : "anonymous");
        ApiResponse<CustomerResponse> response = new ApiResponse<>();

        try {
            Customer customer = new Customer();
            customer.setUser(user);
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
            return ResponseUtil.created("Customer created successfully", mapToResponse(saved));

        } catch (Exception e) {
            logger.error("Error creating customer: {}", e.getMessage(), e);
            return ResponseUtil.serverError("Failed to create customer: " + e.getMessage());
        }
    }

    public ApiResponse<CustomerResponse> updateCustomer(Long id, CustomerRequest request) {
        User user = securityContextUtil.getLoggedInUser();
        Optional<Customer> customerOpt = user != null ? customerRepository.findByIdAndUser(id, user) : customerRepository.findById(id);

        if (customerOpt.isEmpty()) {
            return ResponseUtil.notFound("Customer not found with id: " + id);
        }

        try {
            Customer customer = customerOpt.get();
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

            Customer updated = customerRepository.save(customer);
            return ResponseUtil.success("Customer updated successfully", mapToResponse(updated));
        } catch (Exception e) {
            logger.error("Error updating customer: {}", e.getMessage(), e);
            return ResponseUtil.serverError("Failed to update customer: " + e.getMessage());
        }
    }

    public ApiResponse<List<CustomerResponse>> getAllCustomers() {
        User user = securityContextUtil.getLoggedInUser();
        logger.info("Fetching all customers for user: {}", user != null ? user.getEmail() : "all");

        try {
            ensureDefaultCashCustomer(user);
            List<Customer> customersList = user != null ? customerRepository.findByUser(user) : customerRepository.findAll();
            List<CustomerResponse> responses = customersList.stream().map(this::mapToResponse).collect(Collectors.toList());
            return ResponseUtil.success("Customers retrieved successfully", responses);
        } catch (Exception e) {
            logger.error("Error fetching customers: {}", e.getMessage(), e);
            return ResponseUtil.serverError("Failed to fetch customers");
        }
    }

    private void ensureDefaultCashCustomer(User user) {
        if (user == null) return;
        List<Customer> userCustomers = customerRepository.findByUser(user);
        boolean hasCashSale = userCustomers.stream()
                .anyMatch(c -> "Cash Sale".equalsIgnoreCase(c.getCustomerName()));
        if (!hasCashSale) {
            Customer cashCustomer = new Customer();
            cashCustomer.setUser(user);
            cashCustomer.setCustomerName("Cash Sale");
            cashCustomer.setMobile("9999999999");
            cashCustomer.setEmail("cashsale@store.local");
            cashCustomer.setCustomerType("Retail");
            cashCustomer.setBillingAddress1("Counter Sale / Walk-in");
            cashCustomer.setBillingCity("Store Counter");
            customerRepository.save(cashCustomer);
            logger.info("Auto-created default 'Cash Sale' customer for user: {}", user.getEmail());
        }
    }

    public ApiResponse<CustomerResponse> getCustomerById(Long id) {
        User user = securityContextUtil.getLoggedInUser();
        Optional<Customer> customerOpt = user != null ? customerRepository.findByIdAndUser(id, user) : customerRepository.findById(id);

        if (customerOpt.isEmpty()) {
            return ResponseUtil.notFound("Customer not found with id: " + id);
        }
        return ResponseUtil.success("Customer details", mapToResponse(customerOpt.get()));
    }

    public ApiResponse<Void> deleteCustomer(Long id) {
        User user = securityContextUtil.getLoggedInUser();
        Optional<Customer> customerOpt = user != null ? customerRepository.findByIdAndUser(id, user) : customerRepository.findById(id);

        if (customerOpt.isEmpty()) {
            return ResponseUtil.notFound("Customer not found with id: " + id);
        }
        customerRepository.delete(customerOpt.get());
        return ResponseUtil.success("Customer deleted successfully", null);
    }

    private CustomerResponse mapToResponse(Customer saved) {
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
    }
}
