package com.hr.hrsystem.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.hr.hrsystem.dto.EmployeeRequestDTO;
import com.hr.hrsystem.dto.EmployeeResponseDTO;
import com.hr.hrsystem.entity.Department;
import com.hr.hrsystem.entity.Employee;
import com.hr.hrsystem.exception.DuplicateEmailException;
import com.hr.hrsystem.exception.ResourceNotFoundException;
import com.hr.hrsystem.repository.DepartmentRepository;
import com.hr.hrsystem.repository.EmployeeRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;  // ← New add kiya

    // ─── GET ALL (only ACTIVE) ─────────────────────────────
    public List<EmployeeResponseDTO> getAllEmployees() {
        return employeeRepository.findByStatus("ACTIVE")
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // ─── GET BY ID ─────────────────────────────────────────
    public EmployeeResponseDTO getEmployeeById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with id: " + id));
        return mapToResponseDTO(employee);
    }

    // ─── CREATE ────────────────────────────────────────────
    public EmployeeResponseDTO createEmployee(EmployeeRequestDTO requestDTO) {

        // Email duplicate check
        if (employeeRepository.existsByEmail(requestDTO.getEmail())) {
            throw new DuplicateEmailException(
                    "Email already exists: " + requestDTO.getEmail());
        }

        // Department fetch karo
        Department department = departmentRepository
                .findById(requestDTO.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department not found with id: " + requestDTO.getDepartmentId()));

        Employee employee = mapToEntity(requestDTO);
        employee.setDepartment(department);  // Department assign karo
        employee.setStatus("ACTIVE");

        return mapToResponseDTO(employeeRepository.save(employee));
    }

    // ─── UPDATE ────────────────────────────────────────────
    public EmployeeResponseDTO updateEmployee(Long id, EmployeeRequestDTO requestDTO) {

        Employee existing = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with id: " + id));

        // Department fetch karo
        Department department = departmentRepository
                .findById(requestDTO.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department not found with id: " + requestDTO.getDepartmentId()));

        existing.setFirstName(requestDTO.getFirstName());
        existing.setLastName(requestDTO.getLastName());
        existing.setPhone(requestDTO.getPhone());
        existing.setSalary(requestDTO.getSalary());
        existing.setHireDate(requestDTO.getHireDate());
        existing.setDepartment(department);  // Department update karo

        return mapToResponseDTO(employeeRepository.save(existing));
    }

    // ─── DELETE (Soft Delete) ──────────────────────────────
    public String deleteEmployee(Long id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with id: " + id));

        employee.setStatus("INACTIVE");
        employeeRepository.save(employee);
        return "Employee deactivated successfully";
    }

    // ─── RESPONSE MAPPER ───────────────────────────────────
    private EmployeeResponseDTO mapToResponseDTO(Employee emp) {

        EmployeeResponseDTO dto = new EmployeeResponseDTO();
        dto.setId(emp.getId());
        dto.setFirstName(emp.getFirstName());
        dto.setLastName(emp.getLastName());
        dto.setEmail(emp.getEmail());
        dto.setPhone(emp.getPhone());
        dto.setHireDate(emp.getHireDate());
        dto.setSalary(emp.getSalary());
        dto.setStatus(emp.getStatus());
        dto.setCreatedAt(emp.getCreatedAt());

        // Department info add karo
        if (emp.getDepartment() != null) {
            dto.setDepartmentId(emp.getDepartment().getId());
            dto.setDepartmentName(emp.getDepartment().getName());
        }

        return dto;
    }

    // ─── ENTITY MAPPER ─────────────────────────────────────
    private Employee mapToEntity(EmployeeRequestDTO dto) {

        Employee emp = new Employee();
        emp.setFirstName(dto.getFirstName());
        emp.setLastName(dto.getLastName());
        emp.setEmail(dto.getEmail());
        emp.setPhone(dto.getPhone());
        emp.setHireDate(dto.getHireDate());
        emp.setSalary(dto.getSalary());
        // Department mapToEntity mein set nahi kar rahe
        // createEmployee/updateEmployee mein set ho raha hai
        return emp;
    }
}