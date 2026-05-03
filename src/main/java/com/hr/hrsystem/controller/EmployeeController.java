package com.hr.hrsystem.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hr.hrsystem.dto.EmployeeRequestDTO;
import com.hr.hrsystem.dto.EmployeeResponseDTO;
import com.hr.hrsystem.service.EmployeeService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") 
public class EmployeeController {
	private final EmployeeService employeeService;


    // GET all employees
    // URL: GET http://localhost:8080/api/employees
    @GetMapping
    public ResponseEntity<List<EmployeeResponseDTO>> getAllEmployees() {
    	List<EmployeeResponseDTO> data=employeeService.getAllEmployees();
    	return new ResponseEntity<List<EmployeeResponseDTO>>(data, HttpStatus.OK);
    }

    // GET employee by ID
    // URL: GET http://localhost:8080/api/employees/1
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponseDTO> getEmployeeById(@PathVariable Long id) {
    	 EmployeeResponseDTO data=employeeService.getEmployeeById(id);
        return new ResponseEntity<>(data,HttpStatus.OK);
    }
    
 // CREATE new employee
    // URL: POST http://localhost:8080/api/employees
    @PostMapping
    public ResponseEntity<EmployeeResponseDTO> createEmployee(
          @Valid  @RequestBody EmployeeRequestDTO requestDTO) {
        EmployeeResponseDTO response = employeeService.createEmployee(requestDTO);
        return new ResponseEntity<EmployeeResponseDTO>(response,HttpStatus.CREATED);
    }

    // UPDATE employee
    // URL: PUT http://localhost:8080/api/employees/1
    @PutMapping("/{id}")
    public ResponseEntity<EmployeeResponseDTO> updateEmployee(
            @PathVariable Long id,
           @Valid @RequestBody EmployeeRequestDTO requestDTO) {
    	EmployeeResponseDTO data=employeeService.updateEmployee(id, requestDTO);
        return new ResponseEntity<EmployeeResponseDTO>(data,HttpStatus.OK);
    }
    // DELETE (soft delete) employee
    // URL: DELETE http://localhost:8080/api/employees/1
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEmployee(@PathVariable Long id) {
    	String  data=employeeService.deleteEmployee(id);
        return new ResponseEntity<String>(data,HttpStatus.OK);
    }

}
