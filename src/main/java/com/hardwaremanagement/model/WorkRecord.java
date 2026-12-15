package com.hardwaremanagement.model;

import com.hardwaremanagement.model.base.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "work_records")
public class WorkRecord extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(nullable = false)
    private LocalDate workDate;

    @Column(precision = 5, scale = 2)
    private BigDecimal hoursWorked;

    @Column(precision = 5, scale = 2)
    private BigDecimal overtimeHours;

    private Integer tasksCompleted;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(nullable = false)
    private String recordedBy;


    public static class WorkRecordBuilder {
        private Long id;
        private Employee employee;
        private LocalDate workDate;
        private BigDecimal hoursWorked;
        private BigDecimal overtimeHours;
        private Integer tasksCompleted;
        private String notes;
        private String recordedBy;

        WorkRecordBuilder() {
        }

        public WorkRecord.WorkRecordBuilder id(final Long id) {
            this.id = id;
            return this;
        }

        public WorkRecord.WorkRecordBuilder employee(final Employee employee) {
            this.employee = employee;
            return this;
        }

        public WorkRecord.WorkRecordBuilder workDate(final LocalDate workDate) {
            this.workDate = workDate;
            return this;
        }

        public WorkRecord.WorkRecordBuilder hoursWorked(final BigDecimal hoursWorked) {
            this.hoursWorked = hoursWorked;
            return this;
        }

        public WorkRecord.WorkRecordBuilder overtimeHours(final BigDecimal overtimeHours) {
            this.overtimeHours = overtimeHours;
            return this;
        }

        public WorkRecord.WorkRecordBuilder tasksCompleted(final Integer tasksCompleted) {
            this.tasksCompleted = tasksCompleted;
            return this;
        }

        public WorkRecord.WorkRecordBuilder notes(final String notes) {
            this.notes = notes;
            return this;
        }

        public WorkRecord.WorkRecordBuilder recordedBy(final String recordedBy) {
            this.recordedBy = recordedBy;
            return this;
        }

        public WorkRecord build() {
            return new WorkRecord(this.id, this.employee, this.workDate, this.hoursWorked, this.overtimeHours, this.tasksCompleted, this.notes, this.recordedBy);
        }

        @java.lang.Override
        public java.lang.String toString() {
            return "WorkRecord.WorkRecordBuilder(id=" + this.id + ", employee=" + this.employee + ", workDate=" + this.workDate + ", hoursWorked=" + this.hoursWorked + ", overtimeHours=" + this.overtimeHours + ", tasksCompleted=" + this.tasksCompleted + ", notes=" + this.notes + ", recordedBy=" + this.recordedBy + ")";
        }
    }

    public static WorkRecord.WorkRecordBuilder builder() {
        return new WorkRecord.WorkRecordBuilder();
    }

    public Long getId() {
        return this.id;
    }

    public Employee getEmployee() {
        return this.employee;
    }

    public LocalDate getWorkDate() {
        return this.workDate;
    }

    public BigDecimal getHoursWorked() {
        return this.hoursWorked;
    }

    public BigDecimal getOvertimeHours() {
        return this.overtimeHours;
    }

    public Integer getTasksCompleted() {
        return this.tasksCompleted;
    }

    public String getNotes() {
        return this.notes;
    }

    public String getRecordedBy() {
        return this.recordedBy;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setEmployee(final Employee employee) {
        this.employee = employee;
    }

    public void setWorkDate(final LocalDate workDate) {
        this.workDate = workDate;
    }

    public void setHoursWorked(final BigDecimal hoursWorked) {
        this.hoursWorked = hoursWorked;
    }

    public void setOvertimeHours(final BigDecimal overtimeHours) {
        this.overtimeHours = overtimeHours;
    }

    public void setTasksCompleted(final Integer tasksCompleted) {
        this.tasksCompleted = tasksCompleted;
    }

    public void setNotes(final String notes) {
        this.notes = notes;
    }

    public void setRecordedBy(final String recordedBy) {
        this.recordedBy = recordedBy;
    }

    public WorkRecord() {
    }

    public WorkRecord(final Long id, final Employee employee, final LocalDate workDate, final BigDecimal hoursWorked, final BigDecimal overtimeHours, final Integer tasksCompleted, final String notes, final String recordedBy) {
        this.id = id;
        this.employee = employee;
        this.workDate = workDate;
        this.hoursWorked = hoursWorked;
        this.overtimeHours = overtimeHours;
        this.tasksCompleted = tasksCompleted;
        this.notes = notes;
        this.recordedBy = recordedBy;
    }
}
