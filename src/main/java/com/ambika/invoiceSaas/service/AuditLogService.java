package com.ambika.invoiceSaas.service;

import com.ambika.invoiceSaas.entity.AuditLog;
import com.ambika.invoiceSaas.entity.User;
import com.ambika.invoiceSaas.repository.AuditLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
public class AuditLogService {

    private static final Logger log = LoggerFactory.getLogger(AuditLogService.class);

    @Autowired
    private AuditLogRepository auditLogRepository;

    /**
     * Records an audit event independently of caller transaction (REQUIRES_NEW)
     * so failure in business flow or rollback still keeps the audit trace if desired,
     * or successful operations are permanently committed.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(User user, String actionType, String referenceNumber, String status, String details) {
        try {
            AuditLog audit = new AuditLog();
            String mobile = user != null ? user.getMobileNumber() : MDC.get("userMobile");
            String email = user != null ? user.getEmail() : null;

            audit.setUserMobile(mobile != null ? mobile : "anonymous");
            audit.setUserEmail(email != null ? email : "anonymous");
            audit.setActionType(actionType);
            audit.setReferenceNumber(referenceNumber);
            audit.setStatus(status != null ? status : "SUCCESS");
            audit.setDetails(details);
            audit.setTraceId(MDC.get("traceId"));
            audit.setCreatedAt(LocalDateTime.now());

            auditLogRepository.save(audit);
            log.debug("[DB-AUDIT-SAVED] [{}] Ref: {} by Mob: {}", actionType, referenceNumber, mobile);
        } catch (Exception ex) {
            log.error("[DB-AUDIT-ERROR] Failed to save audit log: {}", ex.getMessage());
        }
    }

    public Page<AuditLog> getLogs(String mobile, String action, LocalDate fromDate, LocalDate toDate, int page, int size) {
        String cleanMobile = (mobile != null && !mobile.isBlank()) ? mobile.trim() : null;
        String cleanAction = (action != null && !action.isBlank() && !"ALL".equalsIgnoreCase(action)) ? action.trim() : null;
        LocalDateTime start = fromDate != null ? fromDate.atStartOfDay() : null;
        LocalDateTime end = toDate != null ? toDate.atTime(LocalTime.MAX) : null;

        return auditLogRepository.findFilteredLogs(cleanMobile, cleanAction, start, end, PageRequest.of(page, size));
    }
}
