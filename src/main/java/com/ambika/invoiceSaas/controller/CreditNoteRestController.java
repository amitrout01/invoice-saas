package com.ambika.invoiceSaas.controller;

import com.ambika.invoiceSaas.request.CreditNoteRequest;
import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.response.CreditNoteResponse;
import com.ambika.invoiceSaas.service.CreditNoteService;
import com.ambika.invoiceSaas.service.PdfCreditNoteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/credit-notes")
public class CreditNoteRestController {

    @Autowired
    private CreditNoteService creditNoteService;

    @Autowired
    private PdfCreditNoteService pdfCreditNoteService;

    @PostMapping
    public ResponseEntity<ApiResponse<CreditNoteResponse>> createCreditNote(@Valid @RequestBody CreditNoteRequest request) {
        ApiResponse<CreditNoteResponse> response = creditNoteService.createCreditNote(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CreditNoteResponse>>> getAllCreditNotes() {
        ApiResponse<List<CreditNoteResponse>> response = creditNoteService.getAllCreditNotes();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CreditNoteResponse>> getCreditNoteById(@PathVariable Long id) {
        ApiResponse<CreditNoteResponse> response = creditNoteService.getCreditNoteById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadCreditNotePdf(@PathVariable Long id) {
        try {
            byte[] pdfBytes = pdfCreditNoteService.generateCreditNotePdf(id);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=credit_note_" + id + ".pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
