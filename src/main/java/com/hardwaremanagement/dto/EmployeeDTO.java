package com.hardwaremanagement.dto;

import com.hardwaremanagement.model.enums.SalaryType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class EmployeeDTO {
    private Long id;
    @NotBlank(message = "Full name is required")
    @Size(min = 3, max = 15, message = "Full name must be between 3 and 15 characters")
    @Pattern(regexp = "^.*[a-zA-Z].*$", message = "Full name must contain at least one letter")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email")
    @Size(max = 50, message = "Email must be under 50 characters")
    private String email;

    @Pattern(regexp = "^\\+94\\s\\d{2}\\s\\d{3}\\s\\d{4}$", message = "Phone must be in format +94 XX XXX XXXX")
    private String phone;
    @NotBlank(message = "NIC is required")
    @Pattern(regexp = "^(\\d{9}V|\\d{12})$", message = "Invalid NIC format. Use 9 digits + 'V' or 12 digits.")
    private String nic;
    @NotNull(message = "Salary type is required")
    private SalaryType salaryType;
    @NotNull(message = "Base salary is required")
    @DecimalMin(value = "500", message = "Base salary must be at least 500")
    private BigDecimal baseSalary;

    @DecimalMin(value = "0", message = "Overtime hourly rate cannot be negative")
    @DecimalMax(value = "50000", message = "Overtime hourly rate is too large")
    private BigDecimal overtimeHourlyRate;

    private boolean active;

    private static boolean $default$active() {
        return true;
    }

    public static class EmployeeDTOBuilder {
        private Long id;
        private String fullName;
        private String email;
        private String phone;
        private String nic;
        private SalaryType salaryType;
        private BigDecimal baseSalary;
        private BigDecimal overtimeHourlyRate;
        private boolean active$set;
        private boolean active$value;

        EmployeeDTOBuilder() {
        }

        public EmployeeDTO.EmployeeDTOBuilder id(final Long id) {
            this.id = id;
            return this;
        }

        public EmployeeDTO.EmployeeDTOBuilder fullName(final String fullName) {
            this.fullName = fullName;
            return this;
        }

        public EmployeeDTO.EmployeeDTOBuilder email(final String email) {
            this.email = email;
            return this;
        }

        public EmployeeDTO.EmployeeDTOBuilder phone(final String phone) {
            this.phone = phone;
            return this;
        }

        public EmployeeDTO.EmployeeDTOBuilder nic(final String nic) {
            this.nic = nic;
            return this;
        }

        public EmployeeDTO.EmployeeDTOBuilder salaryType(final SalaryType salaryType) {
            this.salaryType = salaryType;
            return this;
        }

        public EmployeeDTO.EmployeeDTOBuilder baseSalary(final BigDecimal baseSalary) {
            this.baseSalary = baseSalary;
            return this;
        }

        public EmployeeDTO.EmployeeDTOBuilder overtimeHourlyRate(final BigDecimal overtimeHourlyRate) {
            this.overtimeHourlyRate = overtimeHourlyRate;
            return this;
        }

        public EmployeeDTO.EmployeeDTOBuilder active(final boolean active) {
            this.active$value = active;
            active$set = true;
            return this;
        }

        public EmployeeDTO build() {
            boolean active$value = this.active$value;
            if (!this.active$set)
                active$value = EmployeeDTO.$default$active();
            return new EmployeeDTO(this.id, this.fullName, this.email, this.phone, this.nic, this.salaryType, this.baseSalary,
                    this.overtimeHourlyRate, active$value);
        }

        @java.lang.Override
        public java.lang.String toString() {
            return "EmployeeDTO.EmployeeDTOBuilder(id=" + this.id + ", fullName=" + this.fullName + ", email="
                    + this.email + ", phone=" + this.phone + ", salaryType=" + this.salaryType + ", baseSalary="
                    + this.baseSalary + ", overtimeHourlyRate=" + this.overtimeHourlyRate + ", active$value=" + this.active$value + ")";
        }
    }

    public static EmployeeDTO.EmployeeDTOBuilder builder() {
        return new EmployeeDTO.EmployeeDTOBuilder();
    }

    public Long getId() {
        return this.id;
    }

    public String getFullName() {
        return this.fullName;
    }

    public String getEmail() {
        return this.email;
    }

    public String getPhone() {
        return this.phone;
    }

    public String getNic() {
        return this.nic;
    }

    public SalaryType getSalaryType() {
        return this.salaryType;
    }

    public BigDecimal getBaseSalary() {
        return this.baseSalary;
    }

    public BigDecimal getOvertimeHourlyRate() {
        return this.overtimeHourlyRate;
    }

    public boolean isActive() {
        return this.active;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setFullName(final String fullName) {
        this.fullName = fullName;
    }

    public void setEmail(final String email) {
        this.email = email;
    }

    public void setPhone(final String phone) {
        this.phone = phone;
    }

    public void setNic(final String nic) {
        this.nic = nic;
    }

    public void setSalaryType(final SalaryType salaryType) {
        this.salaryType = salaryType;
    }

    public void setBaseSalary(final BigDecimal baseSalary) {
        this.baseSalary = baseSalary;
    }

    public void setOvertimeHourlyRate(final BigDecimal overtimeHourlyRate) {
        this.overtimeHourlyRate = overtimeHourlyRate;
    }

    public void setActive(final boolean active) {
        this.active = active;
    }

    public EmployeeDTO() {
        this.active = EmployeeDTO.$default$active();
    }

    public EmployeeDTO(final Long id, final String fullName, final String email, final String phone, final String nic,
            final SalaryType salaryType, final BigDecimal baseSalary, final BigDecimal overtimeHourlyRate, final boolean active) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.nic = nic;
        this.salaryType = salaryType;
        this.baseSalary = baseSalary;
        this.overtimeHourlyRate = overtimeHourlyRate;
        this.active = active;
    }
}
