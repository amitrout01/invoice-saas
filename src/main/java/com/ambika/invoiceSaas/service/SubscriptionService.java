package com.ambika.invoiceSaas.service;

import com.ambika.invoiceSaas.entity.Subscription;
import com.ambika.invoiceSaas.entity.User;
import com.ambika.invoiceSaas.repository.InvoiceRepository;
import com.ambika.invoiceSaas.repository.SubscriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Service
public class SubscriptionService {

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Transactional
    public Subscription getOrCreateSubscription(User user) {
        Optional<Subscription> opt = subscriptionRepository.findByUser(user);
        if (opt.isPresent()) {
            Subscription sub = opt.get();
            // Check expiry
            if (sub.getEndDate() != null && LocalDate.now().isAfter(sub.getEndDate()) && !"EXPIRED".equals(sub.getStatus())) {
                sub.setStatus("EXPIRED");
                return subscriptionRepository.save(sub);
            }
            return sub;
        }

        // Initialize Free Trial (14 days + 30 Invoices limit)
        Subscription trial = new Subscription();
        trial.setUser(user);
        trial.setPlanType("FREE_TRIAL");
        trial.setStartDate(LocalDate.now());
        trial.setEndDate(LocalDate.now().plusDays(14));
        trial.setInvoiceQuota(30);
        trial.setStatus("ACTIVE");
        return subscriptionRepository.save(trial);
    }

    public void validateCanCreateInvoice(User user) {
        Subscription sub = getOrCreateSubscription(user);
        
        if ("EXPIRED".equalsIgnoreCase(sub.getStatus()) || LocalDate.now().isAfter(sub.getEndDate())) {
            throw new RuntimeException("Your subscription/trial has expired on " + sub.getEndDate() + ". Please renew your plan using the PhonePe QR code to continue creating invoices.");
        }

        if (sub.getInvoiceQuota() != null && sub.getInvoiceQuota() > 0) {
            long totalInvoices = invoiceRepository.countByUser(user);
            if (totalInvoices >= sub.getInvoiceQuota()) {
                throw new RuntimeException("Invoice limit reached (" + totalInvoices + "/" + sub.getInvoiceQuota() + "). Please upgrade your plan to Gold (Unlimited) using QR code.");
            }
        }
    }

    @Transactional
    public Subscription submitQrPayment(User user, String plan, BigDecimal amount, String utr) {
        Subscription sub = getOrCreateSubscription(user);
        sub.setRequestedPlan(plan);
        sub.setPaidAmount(amount);
        sub.setPaymentUtr(utr);
        sub.setPaymentSubmissionDate(LocalDate.now());
        sub.setStatus("PENDING_VERIFICATION");

        // If amount matches standard plans, grant immediate provisional 1-year activation for seamless customer flow
        if (amount != null && (amount.compareTo(BigDecimal.valueOf(999)) >= 0 || amount.compareTo(BigDecimal.valueOf(1999)) >= 0)) {
            if ("GOLD_YEARLY".equalsIgnoreCase(plan) || amount.compareTo(BigDecimal.valueOf(1999)) >= 0) {
                sub.setPlanType("GOLD_YEARLY");
                sub.setInvoiceQuota(-1); // Unlimited
            } else {
                sub.setPlanType("SILVER_YEARLY");
                sub.setInvoiceQuota(500);
            }
            sub.setStartDate(LocalDate.now());
            sub.setEndDate(LocalDate.now().plusYears(1));
            sub.setStatus("ACTIVE");
        }

        return subscriptionRepository.save(sub);
    }
}
