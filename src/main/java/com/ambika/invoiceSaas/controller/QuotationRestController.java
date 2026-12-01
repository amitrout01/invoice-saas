package com.ambika.invoiceSaas.controller;

import com.ambika.invoiceSaas.request.InvoiceRequest;
import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.response.InvoiceResponse;
import com.ambika.invoiceSaas.service.QuotationService;
import com.ambika.invoiceSaas.util.ResponseUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/quotations")
public class QuotationRestController {

    @Autowired
    private QuotationService quotationService;

    @GetMapping
    public ApiResponse<List<Map<String, Object>>> getQuotations() {
        List<Map<String, Object>> list = quotationService.getQuotationsForUser();
        return ResponseUtil.success("Quotations fetched", list);
    }

    @PostMapping
    public ApiResponse<Map<String, Object>> createQuotation(@RequestBody InvoiceRequest request) {
        return quotationService.createQuotation(request);
    }

    @PostMapping("/{id}/convert-to-invoice")
    public ApiResponse<InvoiceResponse> convertToInvoice(@PathVariable Long id) {
        return quotationService.convertToInvoice(id);
    }
}
