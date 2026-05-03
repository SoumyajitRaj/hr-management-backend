package com.hr.hrsystem.controller;

import com.hr.hrsystem.dto.LeaveActionDTO;
import com.hr.hrsystem.dto.LeaveRequestDTO;
import com.hr.hrsystem.dto.LeaveResponseDTO;
import com.hr.hrsystem.service.LeaveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class LeaveController {

    private final LeaveService leaveService;

    // Apply leave
    // POST /api/leaves/apply
    @PostMapping("/apply")
    public ResponseEntity<LeaveResponseDTO> applyLeave(
            @Valid @RequestBody LeaveRequestDTO requestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(leaveService.applyLeave(requestDTO));
    }

    // Get all leaves
    // GET /api/leaves
    @GetMapping
    public ResponseEntity<List<LeaveResponseDTO>> getAllLeaves() {
        return ResponseEntity.ok(leaveService.getAllLeaves());
    }

    // Get leaves by employee
    // GET /api/leaves/employee/1
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<LeaveResponseDTO>> getLeavesByEmployee(
            @PathVariable Long employeeId) {
        return ResponseEntity.ok(leaveService.getLeavesByEmployee(employeeId));
    }

    // Get pending leaves
    // GET /api/leaves/pending
    @GetMapping("/pending")
    public ResponseEntity<List<LeaveResponseDTO>> getPendingLeaves() {
        return ResponseEntity.ok(leaveService.getPendingLeaves());
    }

    // Approve or Reject leave
    // PUT /api/leaves/1/process
    @PutMapping("/{leaveId}/process")
    public ResponseEntity<LeaveResponseDTO> processLeave(
            @PathVariable Long leaveId,
            @Valid @RequestBody LeaveActionDTO actionDTO) {
        return ResponseEntity.ok(leaveService.processLeave(leaveId, actionDTO));
    }

    // Cancel leave
    // PUT /api/leaves/1/cancel
    @PutMapping("/{leaveId}/cancel")
    public ResponseEntity<String> cancelLeave(
            @PathVariable Long leaveId) {
        return ResponseEntity.ok(leaveService.cancelLeave(leaveId));
    }
}