package com.hms.repository;

import com.hms.entity.Department;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
    boolean existsByNameIgnoreCase(String name);
    Optional<Department> findByNameIgnoreCase(String name);
    Page<Department> findByActiveTrue(Pageable pageable);
    Page<Department> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
