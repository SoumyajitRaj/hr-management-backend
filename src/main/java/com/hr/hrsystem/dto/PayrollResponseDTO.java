package com.hr.hrsystem.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PayrollResponseDTO {

    private Long id;
    private Long employeeId;
    private String employeeName;
    private String departmentName;
    private Integer month;
    private Integer year;

    // Earnings
    private BigDecimal basicSalary;
    private BigDecimal hra;
    private BigDecimal transportAllow;
    private BigDecimal grossSalary;

    // Deductions
    private BigDecimal pfDeduction;
    private BigDecimal taxDeduction;
    private BigDecimal otherDeduction;
    private BigDecimal totalDeduction;

    // Final
    private BigDecimal netSalary;
    private String status;
    private LocalDateTime generatedAt;
}