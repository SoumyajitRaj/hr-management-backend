package com.hr.hrsystem.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LeaveActionDTO {

    @NotBlank(message = "Action is required")
    private String action;  // APPROVED ya REJECTED

    private String remarks; // Manager ka comment
}