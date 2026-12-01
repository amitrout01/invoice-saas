package com.ambika.invoiceSaas.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/quotations")
public class QuotationViewController {

    @GetMapping
    public String showQuotations() {
        return "invoice/quotations";
    }

    @GetMapping("/create")
    public String showCreateQuotation() {
        return "invoice/create-quotation";
    }
}
