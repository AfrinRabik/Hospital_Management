package com.hms.config;

import com.hms.entity.Department;
import com.hms.entity.Role;
import com.hms.entity.User;
import com.hms.repository.DepartmentRepository;
import com.hms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Seeds a default Admin account (from env vars, if provided) and the standard
 * hospital departments on first startup. Safe to run on every boot - it only
 * inserts data that does not already exist.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.default-email}")
    private String defaultAdminEmail;

    @Value("${app.admin.default-password}")
    private String defaultAdminPassword;

    @Value("${app.admin.default-name}")
    private String defaultAdminName;

    private static final List<String> DEFAULT_DEPARTMENTS = List.of(
            "Cardiology", "Neurology", "Orthopedics", "Pediatrics", "ENT",
            "Dermatology", "Gynecology", "Oncology", "Urology", "Emergency"
    );

    @Override
    public void run(String... args) {
        seedAdmin();
        seedDepartments();
    }

    private void seedAdmin() {
        if (!StringUtils.hasText(defaultAdminEmail) || !StringUtils.hasText(defaultAdminPassword)) {
            log.info("ADMIN_DEFAULT_EMAIL / ADMIN_DEFAULT_PASSWORD not set - skipping admin seeding");
            return;
        }
        if (userRepository.existsByEmail(defaultAdminEmail.toLowerCase())) {
            return;
        }
        User admin = User.builder()
                .fullName(defaultAdminName)
                .email(defaultAdminEmail.toLowerCase())
                .phoneNumber("0000000000")
                .password(passwordEncoder.encode(defaultAdminPassword))
                .role(Role.ADMIN)
                .enabled(true)
                .build();
        userRepository.save(admin);
        log.info("Seeded default admin account: {}", defaultAdminEmail);
    }

    private void seedDepartments() {
        for (String name : DEFAULT_DEPARTMENTS) {
            if (!departmentRepository.existsByNameIgnoreCase(name)) {
                departmentRepository.save(Department.builder()
                        .name(name)
                        .description(name + " department")
                        .active(true)
                        .build());
            }
        }
    }
}
