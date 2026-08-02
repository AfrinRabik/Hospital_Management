package com.hms.dto.doctor;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class DoctorUpdateRequest {
    private String fullName;
    private String phoneNumber;
    private Long departmentId;
    private String specialization;
    private String qualification;

    @Min(value = 0, message = "Experience cannot be negative")
    private Integer experienceYears;

    @DecimalMin(value = "0.0", inclusive = true, message = "Consultation fee cannot be negative")
    private BigDecimal consultationFee;

    private String licenseNumber;
    private String bio;
    private Boolean available;
}
