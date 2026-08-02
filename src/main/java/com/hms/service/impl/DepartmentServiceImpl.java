package com.hms.service.impl;

import com.hms.dto.department.DepartmentRequest;
import com.hms.dto.department.DepartmentResponse;
import com.hms.entity.Department;
import com.hms.exception.DuplicateResourceException;
import com.hms.exception.InvalidRequestException;
import com.hms.exception.ResourceNotFoundException;
import com.hms.repository.DepartmentRepository;
import com.hms.repository.DoctorRepository;
import com.hms.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final DoctorRepository doctorRepository;

    @Override
    @Transactional
    public DepartmentResponse create(DepartmentRequest request) {
        if (departmentRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException("A department with this name already exists");
        }
        Department department = Department.builder()
                .name(request.getName())
                .description(request.getDescription())
                .active(true)
                .build();
        department = departmentRepository.save(department);
        return toResponse(department);
    }

    @Override
    @Transactional
    public DepartmentResponse update(Long id, DepartmentRequest request) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));

        if (!department.getName().equalsIgnoreCase(request.getName())
                && departmentRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException("A department with this name already exists");
        }

        department.setName(request.getName());
        department.setDescription(request.getDescription());
        department = departmentRepository.save(department);
        return toResponse(department);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));

        long doctorCount = doctorRepository.findByDepartmentId(id, Pageable.unpaged()).getTotalElements();
        if (doctorCount > 0) {
            throw new InvalidRequestException(
                    "Cannot delete department with active doctors assigned. Reassign or remove doctors first.");
        }
        departmentRepository.delete(department);
    }

    @Override
    public DepartmentResponse getById(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));
        return toResponse(department);
    }

    @Override
    public Page<DepartmentResponse> getAll(String search, Pageable pageable) {
        Page<Department> page = StringUtils.hasText(search)
                ? departmentRepository.findByNameContainingIgnoreCase(search, pageable)
                : departmentRepository.findAll(pageable);
        return page.map(this::toResponse);
    }

    @Override
    public Page<DepartmentResponse> getActive(Pageable pageable) {
        return departmentRepository.findByActiveTrue(pageable).map(this::toResponse);
    }

    private DepartmentResponse toResponse(Department department) {
        long doctorCount = doctorRepository.findByDepartmentId(department.getId(), Pageable.unpaged()).getTotalElements();
        return DepartmentResponse.builder()
                .id(department.getId())
                .name(department.getName())
                .description(department.getDescription())
                .active(department.isActive())
                .doctorCount(doctorCount)
                .createdAt(department.getCreatedAt())
                .build();
    }
}
