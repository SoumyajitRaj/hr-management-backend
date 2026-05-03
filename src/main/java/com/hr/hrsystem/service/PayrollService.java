package com.hr.hrsystem.service;

import com.hr.hrsystem.dto.PayrollRequestDTO;
import com.hr.hrsystem.dto.PayrollResponseDTO;
import com.hr.hrsystem.entity.Employee;
import com.hr.hrsystem.entity.Payroll;
import com.hr.hrsystem.exception.ResourceNotFoundException;
import com.hr.hrsystem.repository.EmployeeRepository;
import com.hr.hrsystem.repository.PayrollRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PayrollService {

    private final PayrollRepository payrollRepository;
    private final EmployeeRepository employeeRepository;

    // ─── GENERATE PAYROLL ──────────────────────────────────
    public PayrollResponseDTO generatePayroll(PayrollRequestDTO requestDTO) {

        // Employee check
        Employee employee = employeeRepository.findById(requestDTO.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found: " + requestDTO.getEmployeeId()));

        // Duplicate check
        if (payrollRepository.existsByEmployeeIdAndMonthAndYear(
                requestDTO.getEmployeeId(),
                requestDTO.getMonth(),
                requestDTO.getYear())) {
            throw new RuntimeException(
                "Payroll already generated for this employee for " +
                requestDTO.getMonth() + "/" + requestDTO.getYear());
        }

        // ── Salary Calculation ──────────────────────────────
        BigDecimal basicSalary = employee.getSalary();

        // HRA = 40% of basic
        BigDecimal hra = basicSalary
                .multiply(new BigDecimal("0.40"))
                .setScale(2, RoundingMode.HALF_UP);

        // Transport Allowance = 10% of basic
        BigDecimal transportAllow = basicSalary
                .multiply(new BigDecimal("0.10"))
                .setScale(2, RoundingMode.HALF_UP);

        // Gross = Basic + HRA + Transport
        BigDecimal grossSalary = basicSalary
                .add(hra)
                .add(transportAllow)
                .setScale(2, RoundingMode.HALF_UP);

        // PF = 12% of basic
        BigDecimal pfDeduction = basicSalary
                .multiply(new BigDecimal("0.12"))
                .setScale(2, RoundingMode.HALF_UP);

        // Tax = 10% of gross (simple calculation)
        BigDecimal taxDeduction = grossSalary
                .multiply(new BigDecimal("0.10"))
                .setScale(2, RoundingMode.HALF_UP);

        // Other deduction (optional)
        BigDecimal otherDeduction = requestDTO.getOtherDeduction() != null
                ? requestDTO.getOtherDeduction()
                : BigDecimal.ZERO;

        // Total deduction
        BigDecimal totalDeduction = pfDeduction
                .add(taxDeduction)
                .add(otherDeduction)
                .setScale(2, RoundingMode.HALF_UP);

        // Net Salary = Gross - Total Deduction
        BigDecimal netSalary = grossSalary
                .subtract(totalDeduction)
                .setScale(2, RoundingMode.HALF_UP);

        // ── Save Payroll ────────────────────────────────────
        Payroll payroll = new Payroll();
        payroll.setEmployee(employee);
        payroll.setMonth(requestDTO.getMonth());
        payroll.setYear(requestDTO.getYear());
        payroll.setBasicSalary(basicSalary);
        payroll.setHra(hra);
        payroll.setTransportAllow(transportAllow);
        payroll.setGrossSalary(grossSalary);
        payroll.setPfDeduction(pfDeduction);
        payroll.setTaxDeduction(taxDeduction);
        payroll.setOtherDeduction(otherDeduction);
        payroll.setTotalDeduction(totalDeduction);
        payroll.setNetSalary(netSalary);
        payroll.setStatus("GENERATED");

        return mapToResponseDTO(payrollRepository.save(payroll));
    }

    // ─── GET ALL PAYROLLS ──────────────────────────────────
    public List<PayrollResponseDTO> getAllPayrolls() {
        return payrollRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // ─── GET BY EMPLOYEE ───────────────────────────────────
    public List<PayrollResponseDTO> getPayrollByEmployee(Long employeeId) {
        return payrollRepository.findByEmployeeId(employeeId)
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // ─── GET BY MONTH & YEAR ───────────────────────────────
    public List<PayrollResponseDTO> getPayrollByMonthYear(
            Integer month, Integer year) {
        return payrollRepository.findByMonthAndYear(month, year)
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // ─── GET PAYSLIP ───────────────────────────────────────
    public PayrollResponseDTO getPayslip(
            Long employeeId, Integer month, Integer year) {
        Payroll payroll = payrollRepository
                .findByEmployeeIdAndMonthAndYear(employeeId, month, year)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payroll not found for employee " + employeeId +
                        " for " + month + "/" + year));
        return mapToResponseDTO(payroll);
    }

    // ─── MAPPER ────────────────────────────────────────────
    private PayrollResponseDTO mapToResponseDTO(Payroll p) {

        PayrollResponseDTO dto = new PayrollResponseDTO();
        dto.setId(p.getId());
        dto.setEmployeeId(p.getEmployee().getId());
        dto.setEmployeeName(
            p.getEmployee().getFirstName() + " " +
            p.getEmployee().getLastName()
        );
        if (p.getEmployee().getDepartment() != null) {
            dto.setDepartmentName(p.getEmployee().getDepartment().getName());
        }
        dto.setMonth(p.getMonth());
        dto.setYear(p.getYear());
        dto.setBasicSalary(p.getBasicSalary());
        dto.setHra(p.getHra());
        dto.setTransportAllow(p.getTransportAllow());
        dto.setGrossSalary(p.getGrossSalary());
        dto.setPfDeduction(p.getPfDeduction());
        dto.setTaxDeduction(p.getTaxDeduction());
        dto.setOtherDeduction(p.getOtherDeduction());
        dto.setTotalDeduction(p.getTotalDeduction());
        dto.setNetSalary(p.getNetSalary());
        dto.setStatus(p.getStatus());
        dto.setGeneratedAt(p.getGeneratedAt());
        return dto;
    }
}