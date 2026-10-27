package com.medilink.service;

import com.medilink.model.AuditLog;
import com.medilink.model.User;
import com.medilink.repository.AuditLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class AuditLogService {

    private static final Logger log = LoggerFactory.getLogger(AuditLogService.class);

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Async
    public void logEvent(User user, String action, String ipAddress, String deviceInfo, String details) {
        try {
            AuditLog audit = new AuditLog(user, action, ipAddress, deviceInfo, details);
            auditLogRepository.save(audit);
            log.info("AUDIT LOG: User={} Action={} IP={} Details={}",
                    user != null ? user.getEmail() : "ANONYMOUS", action, ipAddress, details);
        } catch (Exception e) {
            log.error("Failed to write audit log", e);
        }
    }
}
