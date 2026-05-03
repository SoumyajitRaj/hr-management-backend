package com.hr.hrsystem.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DepartmentResponseDTO {

    private Long id;
    private String name;
    private String description;
    private LocalDateTime createdAt;
}