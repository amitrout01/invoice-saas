package com.ambika.invoiceSaas.controller;

import com.ambika.invoiceSaas.request.InvoiceRequest;
import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.response.InvoiceResponse;
import com.ambika.invoiceSaas.service.InvoiceService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/invoices")
public class InvoiceRestController {

    @Autowired
    private InvoiceService invoiceService;

    @PostMapping
    public ResponseEntity<ApiResponse<InvoiceResponse>> createInvoice(@Valid @RequestBody InvoiceRequest request) {
        ApiResponse<InvoiceResponse> response = invoiceService.createInvoice(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<InvoiceResponse>>> getAllInvoices() {
        ApiResponse<List<InvoiceResponse>> response = invoiceService.getAllInvoices();
        return ResponseEntity.ok(response);
    }
}
