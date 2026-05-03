package com.hr.hrsystem;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.hr.hrsystem.repository.EmployeeRepository;

@SpringBootApplication
public class HrManagementSystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(HrManagementSystemApplication.class, args);
	}
	
	@Bean
	CommandLineRunner testDB(EmployeeRepository repo) {
		return args->{
			System.out.println("======DB Test============");
			System.out.println("Total Employees: "+repo.findAll().size());
			repo.findAll().forEach(
					i->System.out.println(i.getFirstName()+" "+i.getLastName())
					);
			System.out.println("====================");
		};
	}

}
