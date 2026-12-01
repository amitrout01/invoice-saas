package com.ambika.invoiceSaas.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "subscriptions")
public class Subscription extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private String planType = "FREE_TRIAL"; // FREE_TRIAL, SILVER_YEARLY, GOLD_YEARLY

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(nullable = false)
    private Integer invoiceQuota = 30; // 30 for trial, 500 for silver, -1 for unlimited gold

    @Column(nullable = false)
    private String status = "ACTIVE"; // ACTIVE, EXPIRED, PENDING_VERIFICATION

    // QR Payment submission details
    private String paymentUtr;
    private BigDecimal paidAmount;
    private LocalDate paymentSubmissionDate;
    private String requestedPlan;

    public Subscription() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getPlanType() { return planType; }
    public void setPlanType(String planType) { this.planType = planType; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public Integer getInvoiceQuota() { return invoiceQuota; }
    public void setInvoiceQuota(Integer invoiceQuota) { this.invoiceQuota = invoiceQuota; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPaymentUtr() { return paymentUtr; }
    public void setPaymentUtr(String paymentUtr) { this.paymentUtr = paymentUtr; }

    public BigDecimal getPaidAmount() { return paidAmount; }
    public void setPaidAmount(BigDecimal paidAmount) { this.paidAmount = paidAmount; }

    public LocalDate getPaymentSubmissionDate() { return paymentSubmissionDate; }
    public void setPaymentSubmissionDate(LocalDate paymentSubmissionDate) { this.paymentSubmissionDate = paymentSubmissionDate; }

    public String getRequestedPlan() { return requestedPlan; }
    public void setRequestedPlan(String requestedPlan) { this.requestedPlan = requestedPlan; }
}
