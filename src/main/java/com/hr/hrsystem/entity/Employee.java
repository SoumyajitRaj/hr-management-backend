package com.hr.hrsystem.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "EMPLOYEES")   
@Data                         
@NoArgsConstructor            
@AllArgsConstructor           
public class Employee {
	
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE,generator = "emp_generator")
	@SequenceGenerator(name="emp_generator",sequenceName   = "EMP_SEQ",allocationSize = 1)
	private Long id;
	
	@Column(name = "FIRST_NAME", nullable = false, length = 50)
    private String firstName;

    @Column(name = "LAST_NAME", nullable = false, length = 50)
    private String lastName;

    @Column(name = "EMAIL", nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "PHONE", length = 15)
    private String phone;

    @Column(name = "HIRE_DATE", nullable = false)
    private LocalDate hireDate;
    
    @Column(name = "SALARY", precision = 10, scale = 2)
    private BigDecimal salary;

    @Column(name = "STATUS", length = 20)
    private String status = "ACTIVE";
    
    
 // Department ke saath Many-to-One relation
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "DEPARTMENT_ID")
    private Department department;

    @Column(name = "CREATED_AT", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "UPDATED_AT")
    private LocalDateTime updatedAt;
    
 
    
    @PrePersist
    public void prePersist() {
    	this.createdAt=LocalDateTime.now();
    	this.updatedAt=LocalDateTime.now();
    	if(this.status==null) {
    		this.status="ACTIVE";
    		
    	}
    }
    @PreUpdate
    public void preUpdate() {
    	this.updatedAt=LocalDateTime.now();
    }
	

}
