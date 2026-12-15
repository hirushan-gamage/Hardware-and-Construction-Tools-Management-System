package com.hardwaremanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PasswordResetDTO {
    @NotBlank(message = "Token is required")
    private String token;
    @NotBlank(message = "New password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String newPassword;
    @NotBlank(message = "Confirm password is required")
    private String confirmPassword;

    public static class PasswordResetDTOBuilder {
        private String token;
        private String newPassword;
        private String confirmPassword;

        PasswordResetDTOBuilder() {
        }

        public PasswordResetDTO.PasswordResetDTOBuilder token(final String token) {
            this.token = token;
            return this;
        }

        public PasswordResetDTO.PasswordResetDTOBuilder newPassword(final String newPassword) {
            this.newPassword = newPassword;
            return this;
        }

        public PasswordResetDTO.PasswordResetDTOBuilder confirmPassword(final String confirmPassword) {
            this.confirmPassword = confirmPassword;
            return this;
        }

        public PasswordResetDTO build() {
            return new PasswordResetDTO(this.token, this.newPassword, this.confirmPassword);
        }

        @java.lang.Override
        public java.lang.String toString() {
            return "PasswordResetDTO.PasswordResetDTOBuilder(token=" + this.token + ", newPassword=" + this.newPassword
                    + ", confirmPassword=" + this.confirmPassword + ")";
        }
    }

    public static PasswordResetDTO.PasswordResetDTOBuilder builder() {
        return new PasswordResetDTO.PasswordResetDTOBuilder();
    }

    public String getToken() {
        return this.token;
    }

    public String getNewPassword() {
        return this.newPassword;
    }

    public String getConfirmPassword() {
        return this.confirmPassword;
    }

    public void setToken(final String token) {
        this.token = token;
    }

    public void setNewPassword(final String newPassword) {
        this.newPassword = newPassword;
    }

    public void setConfirmPassword(final String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

    public PasswordResetDTO() {
    }

    public PasswordResetDTO(final String token, final String newPassword, final String confirmPassword) {
        this.token = token;
        this.newPassword = newPassword;
        this.confirmPassword = confirmPassword;
    }
}
