package com.hardwaremanagement.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

import com.hardwaremanagement.model.base.BaseEntity;

@Entity
@Table(name = "login_audit_logs")
public class LoginAuditLog extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String username;

    private String ipAddress;

    @Column(nullable = false)
    private LocalDateTime loginTime;

    @Column(nullable = false)
    private boolean success;


    public static class LoginAuditLogBuilder {
        private Long id;
        private String username;
        private String ipAddress;
        private LocalDateTime loginTime;
        private boolean success;

        LoginAuditLogBuilder() {
        }


        public LoginAuditLog.LoginAuditLogBuilder id(final Long id) {
            this.id = id;
            return this;
        }

        public LoginAuditLog.LoginAuditLogBuilder username(final String username) {
            this.username = username;
            return this;
        }

        public LoginAuditLog.LoginAuditLogBuilder ipAddress(final String ipAddress) {
            this.ipAddress = ipAddress;
            return this;
        }

        public LoginAuditLog.LoginAuditLogBuilder loginTime(final LocalDateTime loginTime) {
            this.loginTime = loginTime;
            return this;
        }


        public LoginAuditLog.LoginAuditLogBuilder success(final boolean success) {
            this.success = success;
            return this;
        }

        public LoginAuditLog build() {
            return new LoginAuditLog(this.id, this.username, this.ipAddress, this.loginTime, this.success);
        }

        @java.lang.Override
        public java.lang.String toString() {
            return "LoginAuditLog.LoginAuditLogBuilder(id=" + this.id + ", username=" + this.username + ", ipAddress=" + this.ipAddress + ", loginTime=" + this.loginTime + ", success=" + this.success + ")";
        }
    }

    public static LoginAuditLog.LoginAuditLogBuilder builder() {
        return new LoginAuditLog.LoginAuditLogBuilder();
    }

    public Long getId() {
        return this.id;
    }

    public String getUsername() {
        return this.username;
    }

    public String getIpAddress() {
        return this.ipAddress;
    }

    public LocalDateTime getLoginTime() {
        return this.loginTime;
    }

    public boolean isSuccess() {
        return this.success;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setIpAddress(final String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public void setLoginTime(final LocalDateTime loginTime) {
        this.loginTime = loginTime;
    }

    public void setSuccess(final boolean success) {
        this.success = success;
    }

    public LoginAuditLog() {
    }

    public LoginAuditLog(final Long id, final String username, final String ipAddress, final LocalDateTime loginTime, final boolean success) {
        this.id = id;
        this.username = username;
        this.ipAddress = ipAddress;
        this.loginTime = loginTime;
        this.success = success;
    }
}
