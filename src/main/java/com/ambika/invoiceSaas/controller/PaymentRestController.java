package com.ambika.invoiceSaas.controller;

import com.ambika.invoiceSaas.dto.PaymentRequest;
import com.ambika.invoiceSaas.dto.PaymentResponse;
import com.ambika.invoiceSaas.entity.User;
import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.security.SecurityContextUtil;
import com.ambika.invoiceSaas.service.PaymentService;
import com.ambika.invoiceSaas.util.ResponseUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentRestController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private SecurityContextUtil securityContextUtil;

    @PostMapping
    public ResponseEntity<ApiResponse<PaymentResponse>> recordPayment(@RequestBody PaymentRequest request) {
        User user = securityContextUtil.getLoggedInUser();
        if (user == null) {
            return ResponseEntity.status(401).body(ResponseUtil.unauthorized("User not authenticated"));
        }
        try {
            PaymentResponse response = paymentService.recordPayment(request, user);
            return ResponseEntity.ok(ResponseUtil.success("Payment recorded successfully", response));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ResponseUtil.badRequest(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(ResponseUtil.serverError(e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getAllPayments(
            @RequestParam(required = false) String type) {
        User user = securityContextUtil.getLoggedInUser();
        if (user == null) {
            return ResponseEntity.status(401).body(ResponseUtil.unauthorized("User not authenticated"));
        }
        List<PaymentResponse> list = paymentService.getAllPayments(user, type);
        return ResponseEntity.ok(ResponseUtil.success("Payments fetched successfully", list));
    }
}
