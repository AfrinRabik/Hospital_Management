package com.hms.service.impl;

import com.hms.dto.doctor.DoctorCreateRequest;
import com.hms.dto.doctor.DoctorResponse;
import com.hms.dto.doctor.DoctorUpdateRequest;
import com.hms.entity.Department;
import com.hms.entity.Doctor;
import com.hms.entity.Role;
import com.hms.entity.User;
import com.hms.exception.DuplicateResourceException;
import com.hms.exception.ResourceNotFoundException;
import com.hms.repository.DepartmentRepository;
import com.hms.repository.DoctorRepository;
import com.hms.repository.UserRepository;
import com.hms.service.DoctorService;
import com.hms.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class DoctorServiceImpl implements DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Override
    @Transactional
    public DoctorResponse create(DoctorCreateRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("An account with this email already exists");
        }

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department not found with id: " + request.getDepartmentId()));

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail().toLowerCase())
                .phoneNumber(request.getPhoneNumber())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.DOCTOR)
                .enabled(true)
                .build();
        user = userRepository.save(user);

        Doctor doctor = Doctor.builder()
                .user(user)
                .department(department)
                .specialization(request.getSpecialization())
                .qualification(request.getQualification())
                .experienceYears(request.getExperienceYears())
                .consultationFee(request.getConsultationFee())
                .licenseNumber(request.getLicenseNumber())
                .bio(request.getBio())
                .available(true)
                .build();
        doctor = doctorRepository.save(doctor);

        emailService.sendWelcomeEmail(user.getEmail(), user.getFullName(), user.getRole().name());

        return toResponse(doctor);
    }

    @Override
    @Transactional
    public DoctorResponse update(Long doctorId, DoctorUpdateRequest request) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + doctorId));

        User user = doctor.getUser();
        if (StringUtils.hasText(request.getFullName())) {
            user.setFullName(request.getFullName());
        }
        if (StringUtils.hasText(request.getPhoneNumber())) {
            user.setPhoneNumber(request.getPhoneNumber());
        }
        userRepository.save(user);

        if (request.getDepartmentId() != null) {
            Department department = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Department not found with id: " + request.getDepartmentId()));
            doctor.setDepartment(department);
        }
        if (StringUtils.hasText(request.getSpecialization())) {
            doctor.setSpecialization(request.getSpecialization());
        }
        if (StringUtils.hasText(request.getQualification())) {
            doctor.setQualification(request.getQualification());
        }
        if (request.getExperienceYears() != null) {
            doctor.setExperienceYears(request.getExperienceYears());
        }
        if (request.getConsultationFee() != null) {
            doctor.setConsultationFee(request.getConsultationFee());
        }
        if (StringUtils.hasText(request.getLicenseNumber())) {
            doctor.setLicenseNumber(request.getLicenseNumber());
        }
        if (StringUtils.hasText(request.getBio())) {
            doctor.setBio(request.getBio());
        }
        if (request.getAvailable() != null) {
            doctor.setAvailable(request.getAvailable());
        }

        doctor = doctorRepository.save(doctor);
        return toResponse(doctor);
    }

    @Override
    @Transactional
    public void delete(Long doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + doctorId));
        User user = doctor.getUser();
        doctorRepository.delete(doctor);
        userRepository.delete(user);
    }

    @Override
    public DoctorResponse getById(Long doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + doctorId));
        return toResponse(doctor);
    }

    @Override
    public Page<DoctorResponse> getAll(Pageable pageable) {
        return doctorRepository.findAll(pageable).map(this::toResponse);
    }

    @Override
    public Page<DoctorResponse> getByDepartment(Long departmentId, Pageable pageable) {
        return doctorRepository.findByDepartmentId(departmentId, pageable).map(this::toResponse);
    }

    @Override
    public Page<DoctorResponse> search(String query, Pageable pageable) {
        if (!StringUtils.hasText(query)) {
            return doctorRepository.findAll(pageable).map(this::toResponse);
        }
        return doctorRepository.searchDoctors(query, pageable).map(this::toResponse);
    }

    @Override
    @Transactional
    public DoctorResponse setAvailability(Long doctorId, boolean available) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + doctorId));
        doctor.setAvailable(available);
        doctor = doctorRepository.save(doctor);
        return toResponse(doctor);
    }

    private DoctorResponse toResponse(Doctor doctor) {
        User user = doctor.getUser();
        Department department = doctor.getDepartment();
        return DoctorResponse.builder()
                .id(doctor.getId())
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .profileImageUrl(user.getProfileImageUrl())
                .departmentId(department.getId())
                .departmentName(department.getName())
                .specialization(doctor.getSpecialization())
                .qualification(doctor.getQualification())
                .experienceYears(doctor.getExperienceYears())
                .consultationFee(doctor.getConsultationFee())
                .licenseNumber(doctor.getLicenseNumber())
                .available(doctor.isAvailable())
                .bio(doctor.getBio())
                .build();
    }
}
