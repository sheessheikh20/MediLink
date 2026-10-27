package com.medilink.repository;

import com.medilink.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    java.util.List<AuditLog> findAllByOrderByCreatedAtDesc();
    java.util.List<AuditLog> findByUserIdOrderByCreatedAtDesc(Long userId);
}
