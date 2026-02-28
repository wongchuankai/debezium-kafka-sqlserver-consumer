package com.example.cdcconsumer.repository;

import com.example.cdcconsumer.entities.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {}
