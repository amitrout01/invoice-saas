package com.ambika.invoiceSaas.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "system_audit_logs", indexes = {
    @Index(name = "idx_audit_mobile", columnList = "user_mobile"),
    @Index(name = "idx_audit_action", columnList = "action_type"),
    @Index(name = "idx_audit_created_at", columnList = "created_at")
})
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_mobile", length = 30)
    private String userMobile;

    @Column(name = "user_email", length = 150)
    private String userEmail;

    @Column(name = "action_type", nullable = false, length = 80)
    private String actionType; // INVOICE_CREATE, INVOICE_DELETE, PAYMENT_IN, PAYMENT_OUT, SALES_RETURN, EXPENSE_CREATE, etc.

    @Column(name = "reference_number", length = 100)
    private String referenceNumber; // e.g. INV-2026-0001, PAYIN-123, EXP-456, CN-2026-0001

    @Column(length = 20)
    private String status = "SUCCESS"; // SUCCESS, FAILED, WARNING

    @Column(columnDefinition = "TEXT")
    private String details; // Human-readable audit text, amounts, customer/supplier names

    @Column(name = "ip_address", length = 60)
    private String ipAddress;

    @Column(name = "trace_id", length = 30)
    private String traceId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public AuditLog() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUserMobile() { return userMobile; }
    public void setUserMobile(String userMobile) { this.userMobile = userMobile; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }

    public String getReferenceNumber() { return referenceNumber; }
    public void setReferenceNumber(String referenceNumber) { this.referenceNumber = referenceNumber; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }

    public String getTraceId() { return traceId; }
    public void setTraceId(String traceId) { this.traceId = traceId; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
