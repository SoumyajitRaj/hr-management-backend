package com.hr.hrsystem.service;

import com.hr.hrsystem.dto.DepartmentRequestDTO;
import com.hr.hrsystem.dto.DepartmentResponseDTO;
import com.hr.hrsystem.entity.Department;
import com.hr.hrsystem.exception.DuplicateEmailException;
import com.hr.hrsystem.exception.ResourceNotFoundException;
import com.hr.hrsystem.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    // GET ALL
    public List<DepartmentResponseDTO> getAllDepartments() {
        return departmentRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // GET BY ID
    public DepartmentResponseDTO getDepartmentById(Long id) {
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Department not found with id: " + id));
        return mapToResponseDTO(dept);
    }

    // CREATE
    public DepartmentResponseDTO createDepartment(DepartmentRequestDTO requestDTO) {
        if (departmentRepository.existsByName(requestDTO.getName())) {
            throw new DuplicateEmailException(
                "Department already exists: " + requestDTO.getName());
        }
        Department dept = new Department();
        dept.setName(requestDTO.getName());
        dept.setDescription(requestDTO.getDescription());
        return mapToResponseDTO(departmentRepository.save(dept));
    }

    // UPDATE
    public DepartmentResponseDTO updateDepartment(Long id, DepartmentRequestDTO requestDTO) {
        Department existing = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Department not found with id: " + id));
        existing.setName(requestDTO.getName());
        existing.setDescription(requestDTO.getDescription());
        return mapToResponseDTO(departmentRepository.save(existing));
    }

    // DELETE
    public String deleteDepartment(Long id) {
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Department not found with id: " + id));
        departmentRepository.delete(dept);
        return "Department deleted successfully";
    }

    // MAPPER
    private DepartmentResponseDTO mapToResponseDTO(Department dept) {
        DepartmentResponseDTO dto = new DepartmentResponseDTO();
        dto.setId(dept.getId());
        dto.setName(dept.getName());
        dto.setDescription(dept.getDescription());
        dto.setCreatedAt(dept.getCreatedAt());
        return dto;
    }
}