package com.hr.hrsystem.service;

import com.hr.hrsystem.dto.LeaveActionDTO;
import com.hr.hrsystem.dto.LeaveRequestDTO;
import com.hr.hrsystem.dto.LeaveResponseDTO;
import com.hr.hrsystem.entity.Employee;
import com.hr.hrsystem.entity.Leave;
import com.hr.hrsystem.exception.ResourceNotFoundException;
import com.hr.hrsystem.repository.EmployeeRepository;
import com.hr.hrsystem.repository.LeaveRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LeaveService {

    private final LeaveRepository leaveRepository;
    private final EmployeeRepository employeeRepository;

    // ─── APPLY LEAVE ───────────────────────────────────────
    public LeaveResponseDTO applyLeave(LeaveRequestDTO requestDTO) {

        // Employee check karo
        Employee employee = employeeRepository.findById(requestDTO.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with id: " + requestDTO.getEmployeeId()));

        // End date start date se pehle nahi honi chahiye
        if (requestDTO.getEndDate().isBefore(requestDTO.getStartDate())) {
            throw new RuntimeException("End date cannot be before start date");
        }

        // Total days calculate karo
        long totalDays = ChronoUnit.DAYS.between(
                requestDTO.getStartDate(),
                requestDTO.getEndDate()) + 1;

        Leave leave = new Leave();
        leave.setEmployee(employee);
        leave.setLeaveType(requestDTO.getLeaveType());
        leave.setStartDate(requestDTO.getStartDate());
        leave.setEndDate(requestDTO.getEndDate());
        leave.setTotalDays((int) totalDays);
        leave.setReason(requestDTO.getReason());
        leave.setStatus("PENDING");

        return mapToResponseDTO(leaveRepository.save(leave));
    }

    // ─── GET ALL LEAVES ────────────────────────────────────
    public List<LeaveResponseDTO> getAllLeaves() {
        return leaveRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // ─── GET LEAVES BY EMPLOYEE ────────────────────────────
    public List<LeaveResponseDTO> getLeavesByEmployee(Long employeeId) {
        return leaveRepository.findByEmployeeId(employeeId)
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // ─── GET PENDING LEAVES ────────────────────────────────
    public List<LeaveResponseDTO> getPendingLeaves() {
        return leaveRepository.findByStatus("PENDING")
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // ─── APPROVE / REJECT ──────────────────────────────────
    public LeaveResponseDTO processLeave(Long leaveId, LeaveActionDTO actionDTO) {

        Leave leave = leaveRepository.findById(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Leave not found with id: " + leaveId));

        // Sirf PENDING leaves process ho sakti hain
        if (!leave.getStatus().equals("PENDING")) {
            throw new RuntimeException(
                "Leave already " + leave.getStatus() + " — cannot process again");
        }

        // Action validate karo
        if (!actionDTO.getAction().equals("APPROVED") &&
            !actionDTO.getAction().equals("REJECTED")) {
            throw new RuntimeException("Invalid action — use APPROVED or REJECTED");
        }

        leave.setStatus(actionDTO.getAction());
        leave.setRemarks(actionDTO.getRemarks());

        return mapToResponseDTO(leaveRepository.save(leave));
    }

    // ─── CANCEL LEAVE ──────────────────────────────────────
    public String cancelLeave(Long leaveId) {

        Leave leave = leaveRepository.findById(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Leave not found with id: " + leaveId));

        if (!leave.getStatus().equals("PENDING")) {
            throw new RuntimeException("Only PENDING leaves can be cancelled");
        }

        leave.setStatus("CANCELLED");
        leaveRepository.save(leave);
        return "Leave cancelled successfully";
    }

    // ─── MAPPER ────────────────────────────────────────────
    private LeaveResponseDTO mapToResponseDTO(Leave leave) {

        LeaveResponseDTO dto = new LeaveResponseDTO();
        dto.setId(leave.getId());
        dto.setEmployeeId(leave.getEmployee().getId());
        dto.setEmployeeName(
            leave.getEmployee().getFirstName() + " " +
            leave.getEmployee().getLastName()
        );
        dto.setLeaveType(leave.getLeaveType());
        dto.setStartDate(leave.getStartDate());
        dto.setEndDate(leave.getEndDate());
        dto.setTotalDays(leave.getTotalDays());
        dto.setReason(leave.getReason());
        dto.setStatus(leave.getStatus());
        dto.setRemarks(leave.getRemarks());
        dto.setAppliedAt(leave.getAppliedAt());
        return dto;
    }
}