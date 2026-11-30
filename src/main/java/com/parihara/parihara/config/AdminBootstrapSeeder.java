package com.parihara.parihara.config;

import com.parihara.parihara.enums.UserRole;
import com.parihara.parihara.model.Users;
import com.parihara.parihara.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminBootstrapSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.bootstrap.enabled:false}")
    private boolean enabled;

    @Value("${admin.bootstrap.username:admin}")
    private String adminUsername;

    @Value("${admin.bootstrap.email:admin@parihara.local}")
    private String adminEmail;

    @Value("${admin.bootstrap.phone:9999999999}")
    private String adminPhone;

    @Value("${admin.bootstrap.password:}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        if (!enabled) {
            return;
        }
        String username = adminUsername != null ? adminUsername.trim() : "";
        String email = adminEmail != null ? adminEmail.trim() : "";
        String phone = adminPhone != null ? adminPhone.trim() : "";
        String password = adminPassword != null ? adminPassword.trim() : "";

        if (password.length() < 8) {
            log.warn("Admin bootstrap is enabled but ADMIN_PASSWORD is missing or shorter than 8 characters; skipping.");
            return;
        }
        if (userRepository.existsByUserName(username)
                || userRepository.existsByEmailId(email)
                || userRepository.existsByPhoneNumber(phone)) {
            log.info("Bootstrap admin account '{}' already exists; skipping.", username);
            return;
        }

        Users admin = Users.builder()
                .userName(username)
                .emailId(email)
                .phoneNumber(phone)
                .password(passwordEncoder.encode(password))
                .role(UserRole.ADMIN)
                .enabled(true)
                .build();
        userRepository.save(admin);
        log.info("Bootstrapped initial ADMIN account '{}'", username);
    }
}
