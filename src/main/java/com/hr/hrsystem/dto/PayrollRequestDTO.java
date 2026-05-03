package com.hr.hrsystem.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class PayrollRequestDTO {

    @NotNull(message = "Employee ID required")
    private Long employeeId;

    @NotNull(message = "Month required")
    @Min(value = 1, message = "Month must be between 1 and 12")
    @Max(value = 12, message = "Month must be between 1 and 12")
    private Integer month;

    @NotNull(message = "Year required")
    @Min(value = 2000, message = "Invalid year")
    private Integer year;

    // Optional — extra deduction
    private java.math.BigDecimal otherDeduction;
}