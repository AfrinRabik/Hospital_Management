package com.hms.controller;

import com.hms.dto.doctor.DoctorCreateRequest;
import com.hms.dto.doctor.DoctorResponse;
import com.hms.dto.doctor.DoctorUpdateRequest;
import com.hms.service.DoctorService;
import com.hms.util.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/doctors")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Doctors", description = "Doctor management and directory endpoints")
public class DoctorController {

    private final DoctorService doctorService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Add a new doctor (Admin only)")
    public ResponseEntity<ApiResponse<DoctorResponse>> create(@Valid @RequestBody DoctorCreateRequest request) {
        DoctorResponse response = doctorService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Doctor added successfully", response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update doctor details (Admin only)")
    public ResponseEntity<ApiResponse<DoctorResponse>> update(@PathVariable Long id,
                                                               @Valid @RequestBody DoctorUpdateRequest request) {
        DoctorResponse response = doctorService.update(id, request);
        return ResponseEntity.ok(ApiResponse.success("Doctor updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a doctor (Admin only)")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        doctorService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Doctor deleted successfully"));
    }

    @PatchMapping("/{id}/availability")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    @Operation(summary = "Toggle doctor availability")
    public ResponseEntity<ApiResponse<DoctorResponse>> setAvailability(@PathVariable Long id,
                                                                        @RequestParam boolean available) {
        DoctorResponse response = doctorService.setAvailability(id, available);
        return ResponseEntity.ok(ApiResponse.success("Doctor availability updated", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get doctor by id")
    public ResponseEntity<ApiResponse<DoctorResponse>> getById(@PathVariable Long id) {
        DoctorResponse response = doctorService.getById(id);
        return ResponseEntity.ok(ApiResponse.success("Doctor retrieved successfully", response));
    }

    @GetMapping
    @Operation(summary = "List all doctors (paginated)")
    public ResponseEntity<ApiResponse<Page<DoctorResponse>>> getAll(Pageable pageable) {
        Page<DoctorResponse> response = doctorService.getAll(pageable);
        return ResponseEntity.ok(ApiResponse.success("Doctors retrieved successfully", response));
    }

    @GetMapping("/department/{departmentId}")
    @Operation(summary = "List doctors by department")
    public ResponseEntity<ApiResponse<Page<DoctorResponse>>> getByDepartment(@PathVariable Long departmentId,
                                                                              Pageable pageable) {
        Page<DoctorResponse> response = doctorService.getByDepartment(departmentId, pageable);
        return ResponseEntity.ok(ApiResponse.success("Doctors retrieved successfully", response));
    }

    @GetMapping("/search")
    @Operation(summary = "Search doctors by name or specialization")
    public ResponseEntity<ApiResponse<Page<DoctorResponse>>> search(@RequestParam String query, Pageable pageable) {
        Page<DoctorResponse> response = doctorService.search(query, pageable);
        return ResponseEntity.ok(ApiResponse.success("Search results retrieved successfully", response));
    }
}
