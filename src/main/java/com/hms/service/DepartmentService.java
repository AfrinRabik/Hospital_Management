package com.hms.service;

import com.hms.dto.department.DepartmentRequest;
import com.hms.dto.department.DepartmentResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface DepartmentService {
    DepartmentResponse create(DepartmentRequest request);
    DepartmentResponse update(Long id, DepartmentRequest request);
    void delete(Long id);
    DepartmentResponse getById(Long id);
    Page<DepartmentResponse> getAll(String search, Pageable pageable);
    Page<DepartmentResponse> getActive(Pageable pageable);
}
