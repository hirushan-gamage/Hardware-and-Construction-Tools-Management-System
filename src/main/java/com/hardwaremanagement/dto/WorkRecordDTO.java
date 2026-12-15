package com.hardwaremanagement.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.time.LocalDate;

public class WorkRecordDTO {
    @NotNull(message = "Employee is required")
    private Long employeeId;
    @NotNull(message = "Work date is required")
    private LocalDate workDate;
    private BigDecimal hoursWorked;

    @DecimalMin(value = "0", message = "Overtime hours cannot be negative")
    @DecimalMax(value = "24", message = "Overtime hours cannot exceed 24 per day")
    private BigDecimal overtimeHours;

    private Integer tasksCompleted;
    @Pattern(regexp = "^$|^\\s*\\S+(?:\\s+\\S+){2,}\\s*$", message = "Notes must be empty or contain at least 3 words")
    private String notes;

    public static class WorkRecordDTOBuilder {
        private Long employeeId;
        private LocalDate workDate;
        private BigDecimal hoursWorked;
        private BigDecimal overtimeHours;
        private Integer tasksCompleted;
        private String notes;

        WorkRecordDTOBuilder() {
        }

        public WorkRecordDTO.WorkRecordDTOBuilder employeeId(final Long employeeId) {
            this.employeeId = employeeId;
            return this;
        }

        public WorkRecordDTO.WorkRecordDTOBuilder workDate(final LocalDate workDate) {
            this.workDate = workDate;
            return this;
        }

        public WorkRecordDTO.WorkRecordDTOBuilder hoursWorked(final BigDecimal hoursWorked) {
            this.hoursWorked = hoursWorked;
            return this;
        }

        public WorkRecordDTO.WorkRecordDTOBuilder overtimeHours(final BigDecimal overtimeHours) {
            this.overtimeHours = overtimeHours;
            return this;
        }

        public WorkRecordDTO.WorkRecordDTOBuilder tasksCompleted(final Integer tasksCompleted) {
            this.tasksCompleted = tasksCompleted;
            return this;
        }

        public WorkRecordDTO.WorkRecordDTOBuilder notes(final String notes) {
            this.notes = notes;
            return this;
        }

        public WorkRecordDTO build() {
            return new WorkRecordDTO(this.employeeId, this.workDate, this.hoursWorked, this.overtimeHours, this.tasksCompleted, this.notes);
        }

        @java.lang.Override
        public java.lang.String toString() {
            return "WorkRecordDTO.WorkRecordDTOBuilder(employeeId=" + this.employeeId + ", workDate=" + this.workDate
                    + ", hoursWorked=" + this.hoursWorked + ", overtimeHours=" + this.overtimeHours + ", tasksCompleted=" + this.tasksCompleted + ", notes="
                    + this.notes + ")";
        }
    }

    public static WorkRecordDTO.WorkRecordDTOBuilder builder() {
        return new WorkRecordDTO.WorkRecordDTOBuilder();
    }

    public Long getEmployeeId() {
        return this.employeeId;
    }

    public LocalDate getWorkDate() {
        return this.workDate;
    }

    public BigDecimal getHoursWorked() {
        return this.hoursWorked;
    }

    public BigDecimal getOvertimeHours() {
        return overtimeHours;
    }

    public Integer getTasksCompleted() {
        return this.tasksCompleted;
    }

    public String getNotes() {
        return this.notes;
    }

    public void setEmployeeId(final Long employeeId) {
        this.employeeId = employeeId;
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

    public WorkRecordDTO() {
    }

    public WorkRecordDTO(final Long employeeId, final LocalDate workDate, final BigDecimal hoursWorked,
            final BigDecimal overtimeHours, final Integer tasksCompleted, final String notes) {
        this.employeeId = employeeId;
        this.workDate = workDate;
        this.hoursWorked = hoursWorked;
        this.overtimeHours = overtimeHours;
        this.tasksCompleted = tasksCompleted;
        this.notes = notes;
    }
}
