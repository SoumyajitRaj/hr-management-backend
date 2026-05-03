package com.hr.hrsystem.repository;

import com.hr.hrsystem.entity.Payroll;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PayrollRepository extends JpaRepository<Payroll, Long> {

    // Employee ki saari payrolls
    List<Payroll> findByEmployeeId(Long employeeId);

    // Month aur year se
    List<Payroll> findByMonthAndYear(Integer month, Integer year);

    // Specific employee ka specific month
    Optional<Payroll> findByEmployeeIdAndMonthAndYear(
        Long employeeId, Integer month, Integer year);

    // Already exist karta hai?
    boolean existsByEmployeeIdAndMonthAndYear(
        Long employeeId, Integer month, Integer year);
}