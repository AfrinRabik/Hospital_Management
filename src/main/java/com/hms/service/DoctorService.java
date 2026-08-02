package com.hms.service;

import com.hms.dto.doctor.DoctorCreateRequest;
import com.hms.dto.doctor.DoctorResponse;
import com.hms.dto.doctor.DoctorUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface DoctorService {
    DoctorResponse create(DoctorCreateRequest request);
    DoctorResponse update(Long doctorId, DoctorUpdateRequest request);
    void delete(Long doctorId);
    DoctorResponse getById(Long doctorId);
    Page<DoctorResponse> getAll(Pageable pageable);
    Page<DoctorResponse> getByDepartment(Long departmentId, Pageable pageable);
    Page<DoctorResponse> search(String query, Pageable pageable);
    DoctorResponse setAvailability(Long doctorId, boolean available);
}
