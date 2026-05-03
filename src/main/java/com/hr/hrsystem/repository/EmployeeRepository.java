package com.hr.hrsystem.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hr.hrsystem.entity.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long>{
	
	// Email se employee dhundo
	Optional<Employee> findByEmail(String email);
	
	
	// Active employees dhundo
	List<Employee> findByStatus(String status);
	
	
	// Email already exists check
	boolean existsByEmail(String email);

}
