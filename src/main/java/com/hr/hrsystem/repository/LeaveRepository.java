package com.hr.hrsystem.repository;

import com.hr.hrsystem.entity.Leave;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LeaveRepository extends JpaRepository<Leave, Long> {

    // Employee ki saari leaves
    List<Leave> findByEmployeeId(Long employeeId);

    // Status se filter karo
    List<Leave> findByStatus(String status);

    // Employee ki specific status wali leaves
    List<Leave> findByEmployeeIdAndStatus(Long employeeId, String status);
}