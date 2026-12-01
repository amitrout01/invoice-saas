package com.ambika.invoiceSaas.controller;

import com.ambika.invoiceSaas.entity.Subscription;
import com.ambika.invoiceSaas.entity.User;
import com.ambika.invoiceSaas.repository.InvoiceRepository;
import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.security.SecurityContextUtil;
import com.ambika.invoiceSaas.service.SubscriptionService;
import com.ambika.invoiceSaas.util.ResponseUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/subscription")
public class SubscriptionRestController {

    @Autowired
    private SubscriptionService subscriptionService;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private SecurityContextUtil securityContextUtil;

    @GetMapping("/status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSubscriptionStatus() {
        User user = securityContextUtil.getLoggedInUser();
        if (user == null) {
            return ResponseEntity.status(401).body(ResponseUtil.unauthorized("User not authenticated"));
        }

        Subscription sub = subscriptionService.getOrCreateSubscription(user);
        long invoiceCount = invoiceRepository.countByUser(user);

        Map<String, Object> map = new HashMap<>();
        map.put("planType", sub.getPlanType());
        map.put("status", sub.getStatus());
        map.put("startDate", sub.getStartDate());
        map.put("endDate", sub.getEndDate());
        map.put("invoiceQuota", sub.getInvoiceQuota());
        map.put("invoicesUsed", invoiceCount);
        map.put("paymentUtr", sub.getPaymentUtr());
        map.put("requestedPlan", sub.getRequestedPlan());

        return ResponseEntity.ok(ResponseUtil.success("Subscription status fetched", map));
    }

    @PostMapping("/submit-qr-payment")
    public ResponseEntity<ApiResponse<Subscription>> submitQrPayment(@RequestBody Map<String, String> body) {
        User user = securityContextUtil.getLoggedInUser();
        if (user == null) {
            return ResponseEntity.status(401).body(ResponseUtil.unauthorized("User not authenticated"));
        }

        String plan = body.getOrDefault("plan", "SILVER_YEARLY");
        String utr = body.get("utr");
        String amountStr = body.get("amount");

        if (utr == null || utr.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(ResponseUtil.badRequest("Please enter the 12-digit UTR / UPI Transaction ID"));
        }

        BigDecimal amount = BigDecimal.valueOf(999);
        try {
            if (amountStr != null) amount = new BigDecimal(amountStr);
        } catch(Exception ignored) {}

        Subscription updated = subscriptionService.submitQrPayment(user, plan, amount, utr.trim());
        return ResponseEntity.ok(ResponseUtil.success("Payment submitted successfully! Your plan is activated.", updated));
    }
}
