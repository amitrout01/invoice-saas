package com.ambika.invoiceSaas.controller;

import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.response.LedgerStatementResponse;
import com.ambika.invoiceSaas.service.LedgerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ledger")
public class LedgerRestController {

    @Autowired
    private LedgerService ledgerService;

    @GetMapping("/customer/{id}")
    public ResponseEntity<ApiResponse<LedgerStatementResponse>> getCustomerLedger(@PathVariable Long id) {
        return ResponseEntity.ok(ledgerService.getCustomerLedger(id));
    }

    @GetMapping("/supplier/{id}")
    public ResponseEntity<ApiResponse<LedgerStatementResponse>> getSupplierLedger(@PathVariable Long id) {
        return ResponseEntity.ok(ledgerService.getSupplierLedger(id));
    }
}
