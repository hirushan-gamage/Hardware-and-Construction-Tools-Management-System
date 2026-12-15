package com.hardwaremanagement.model;

import com.hardwaremanagement.model.base.BaseEntity;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "password_reset_tokens")
public class PasswordResetToken extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String token;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private LocalDateTime expiryDate;

    @Column(nullable = false)
    private boolean used;

    private static boolean $default$used() {
        return false;
    }


    public static class PasswordResetTokenBuilder {
        private Long id;
        private String token;
        private User user;
        private LocalDateTime expiryDate;
        private boolean used$set;
        private boolean used$value;

        PasswordResetTokenBuilder() {
        }

  
        public PasswordResetToken.PasswordResetTokenBuilder id(final Long id) {
            this.id = id;
            return this;
        }

     
        public PasswordResetToken.PasswordResetTokenBuilder token(final String token) {
            this.token = token;
            return this;
        }


        public PasswordResetToken.PasswordResetTokenBuilder user(final User user) {
            this.user = user;
            return this;
        }


        public PasswordResetToken.PasswordResetTokenBuilder expiryDate(final LocalDateTime expiryDate) {
            this.expiryDate = expiryDate;
            return this;
        }


        public PasswordResetToken.PasswordResetTokenBuilder used(final boolean used) {
            this.used$value = used;
            used$set = true;
            return this;
        }

        public PasswordResetToken build() {
            boolean used$value = this.used$value;
            if (!this.used$set) used$value = PasswordResetToken.$default$used();
            return new PasswordResetToken(this.id, this.token, this.user, this.expiryDate, used$value);
        }

        @java.lang.Override
        public java.lang.String toString() {
            return "PasswordResetToken.PasswordResetTokenBuilder(id=" + this.id + ", token=" + this.token + ", user=" + this.user + ", expiryDate=" + this.expiryDate + ", used$value=" + this.used$value + ")";
        }
    }

    public static PasswordResetToken.PasswordResetTokenBuilder builder() {
        return new PasswordResetToken.PasswordResetTokenBuilder();
    }

    public Long getId() {
        return this.id;
    }

    public String getToken() {
        return this.token;
    }

    public User getUser() {
        return this.user;
    }

    public LocalDateTime getExpiryDate() {
        return this.expiryDate;
    }

    public boolean isUsed() {
        return this.used;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setToken(final String token) {
        this.token = token;
    }

    public void setUser(final User user) {
        this.user = user;
    }

    public void setExpiryDate(final LocalDateTime expiryDate) {
        this.expiryDate = expiryDate;
    }

    public void setUsed(final boolean used) {
        this.used = used;
    }

    public PasswordResetToken() {
        this.used = PasswordResetToken.$default$used();
    }

    public PasswordResetToken(final Long id, final String token, final User user, final LocalDateTime expiryDate, final boolean used) {
        this.id = id;
        this.token = token;
        this.user = user;
        this.expiryDate = expiryDate;
        this.used = used;
    }
}
