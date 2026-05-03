package com.hr.hrsystem.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "PAYROLL")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Payroll {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "payroll_generator")
    @SequenceGenerator(
        name           = "payroll_generator",
        sequenceName   = "PAYROLL_SEQ",
        allocationSize = 1
    )
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "EMPLOYEE_ID", nullable = false)
    private Employee employee;

    @Column(name = "MONTH", nullable = false)
    private Integer month;

    @Column(name = "YEAR", nullable = false)
    private Integer year;

    @Column(name = "BASIC_SALARY", nullable = false)
    private BigDecimal basicSalary;

    @Column(name = "HRA")
    private BigDecimal hra;

    @Column(name = "TRANSPORT_ALLOW")
    private BigDecimal transportAllow;

    @Column(name = "GROSS_SALARY")
    private BigDecimal grossSalary;

    @Column(name = "PF_DEDUCTION")
    private BigDecimal pfDeduction;

    @Column(name = "TAX_DEDUCTION")
    private BigDecimal taxDeduction;

    @Column(name = "OTHER_DEDUCTION")
    private BigDecimal otherDeduction = BigDecimal.ZERO;

    @Column(name = "TOTAL_DEDUCTION")
    private BigDecimal totalDeduction;

    @Column(name = "NET_SALARY")
    private BigDecimal netSalary;

    @Column(name = "STATUS", length = 20)
    private String status = "GENERATED";

    @Column(name = "GENERATED_AT", updatable = false)
    private LocalDateTime generatedAt;

    @PrePersist
    public void prePersist() {
        this.generatedAt = LocalDateTime.now();
    }
}