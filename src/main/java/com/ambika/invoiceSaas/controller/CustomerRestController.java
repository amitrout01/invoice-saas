package com.ambika.invoiceSaas.controller;

import com.ambika.invoiceSaas.request.CustomerRequest;
import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.response.CustomerResponse;
import com.ambika.invoiceSaas.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerRestController {

    @Autowired
    private CustomerService customerService;

    @PostMapping
    public ResponseEntity<ApiResponse<CustomerResponse>> createCustomer(@Valid @RequestBody CustomerRequest request) {
        ApiResponse<CustomerResponse> response = customerService.createCustomer(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CustomerResponse>>> getAllCustomers() {
        ApiResponse<List<CustomerResponse>> response = customerService.getAllCustomers();
        return ResponseEntity.ok(response);
    }
}
