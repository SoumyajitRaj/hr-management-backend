package com.hr.hrsystem.controller;

import com.hr.hrsystem.dto.PayrollRequestDTO;
import com.hr.hrsystem.dto.PayrollResponseDTO;
import com.hr.hrsystem.service.PayrollService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payroll")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PayrollController {

    private final PayrollService payrollService;

    // Generate payroll
    // POST /api/payroll/generate
    @PostMapping("/generate")
    public ResponseEntity<PayrollResponseDTO> generatePayroll(
            @Valid @RequestBody PayrollRequestDTO requestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(payrollService.generatePayroll(requestDTO));
    }

    // Get all payrolls
    // GET /api/payroll
    @GetMapping
    public ResponseEntity<List<PayrollResponseDTO>> getAllPayrolls() {
        return ResponseEntity.ok(payrollService.getAllPayrolls());
    }

    // Get payroll by employee
    // GET /api/payroll/employee/1
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<PayrollResponseDTO>> getPayrollByEmployee(
            @PathVariable Long employeeId) {
        return ResponseEntity.ok(payrollService.getPayrollByEmployee(employeeId));
    }

    // Get payroll by month and year
    // GET /api/payroll/month?month=5&year=2026
    @GetMapping("/month")
    public ResponseEntity<List<PayrollResponseDTO>> getPayrollByMonthYear(
            @RequestParam Integer month,
            @RequestParam Integer year) {
        return ResponseEntity.ok(payrollService.getPayrollByMonthYear(month, year));
    }

    // Get payslip
    // GET /api/payroll/payslip?employeeId=1&month=5&year=2026
    @GetMapping("/payslip")
    public ResponseEntity<PayrollResponseDTO> getPayslip(
            @RequestParam Long employeeId,
            @RequestParam Integer month,
            @RequestParam Integer year) {
        return ResponseEntity.ok(
            payrollService.getPayslip(employeeId, month, year));
    }
}