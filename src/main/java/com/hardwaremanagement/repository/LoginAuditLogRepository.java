package com.hardwaremanagement.repository;

import com.hardwaremanagement.model.LoginAuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LoginAuditLogRepository extends JpaRepository<LoginAuditLog, Long> {
    Page<LoginAuditLog> findAllByOrderByLoginTimeDesc(Pageable pageable);
    Page<LoginAuditLog> findByUsernameContainingIgnoreCaseOrderByLoginTimeDesc(String username, Pageable pageable);
    List<LoginAuditLog> findByLoginTimeBetweenOrderByLoginTimeDesc(LocalDateTime from, LocalDateTime to);
}
