package com.hardwaremanagement.model;

import com.hardwaremanagement.model.base.BaseEntity;
import com.hardwaremanagement.model.enums.SalaryType;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "employees")
public class Employee extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(unique = true)
    private String email;

    private String phone;

    @Column(nullable = false, unique = true)
    private String nic;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SalaryType salaryType;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal baseSalary;

    /** Hourly rate for overtime hours (optional; OT pay is zero if unset). */
    @Column(precision = 12, scale = 2)
    private BigDecimal overtimeHourlyRate;

    @Column(nullable = false)
    private boolean active;

    private static boolean $default$active() {
        return true;
    }


    public static class EmployeeBuilder {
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

        EmployeeBuilder() {
        }

        public Employee.EmployeeBuilder id(final Long id) {
            this.id = id;
            return this;
        }


        public Employee.EmployeeBuilder fullName(final String fullName) {
            this.fullName = fullName;
            return this;
        }

        public Employee.EmployeeBuilder email(final String email) {
            this.email = email;
            return this;
        }

        public Employee.EmployeeBuilder phone(final String phone) {
            this.phone = phone;
            return this;
        }

        public Employee.EmployeeBuilder nic(final String nic) {
            this.nic = nic;
            return this;
        }


        public Employee.EmployeeBuilder salaryType(final SalaryType salaryType) {
            this.salaryType = salaryType;
            return this;
        }


        public Employee.EmployeeBuilder baseSalary(final BigDecimal baseSalary) {
            this.baseSalary = baseSalary;
            return this;
        }

        public Employee.EmployeeBuilder overtimeHourlyRate(final BigDecimal overtimeHourlyRate) {
            this.overtimeHourlyRate = overtimeHourlyRate;
            return this;
        }

    
        public Employee.EmployeeBuilder active(final boolean active) {
            this.active$value = active;
            active$set = true;
            return this;
        }

        public Employee build() {
            boolean active$value = this.active$value;
            if (!this.active$set) active$value = Employee.$default$active();
            return new Employee(this.id, this.fullName, this.email, this.phone, this.nic, this.salaryType, this.baseSalary,
                    this.overtimeHourlyRate, active$value);
        }

        @java.lang.Override
        public java.lang.String toString() {
            return "Employee.EmployeeBuilder(id=" + this.id + ", fullName=" + this.fullName + ", email=" + this.email + ", phone=" + this.phone + ", salaryType=" + this.salaryType + ", baseSalary=" + this.baseSalary + ", overtimeHourlyRate=" + this.overtimeHourlyRate + ", active$value=" + this.active$value + ")";
        }
    }

    public static Employee.EmployeeBuilder builder() {
        return new Employee.EmployeeBuilder();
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

    public Employee() {
        this.active = Employee.$default$active();
    }

    public Employee(final Long id, final String fullName, final String email, final String phone, final String nic, final SalaryType salaryType, final BigDecimal baseSalary, final BigDecimal overtimeHourlyRate, final boolean active) {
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
