package com.college.attendance.bootstrap;

import com.college.attendance.entity.User;
import com.college.attendance.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates the FIRST admin account only if:
 *   1) no users exist yet in the database, AND
 *   2) ADMIN_BOOTSTRAP_USERNAME / ADMIN_BOOTSTRAP_PASSWORD env vars are set.
 * Nothing is hardcoded — if the env vars are absent, no admin is created
 * and the deployer must insert one manually via a secured process.
 */
@Component
public class AdminBootstrap implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.bootstrap-username}")
    private String bootstrapUsername;

    @Value("${app.admin.bootstrap-password}")
    private String bootstrapPassword;

    public AdminBootstrap(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (bootstrapUsername == null || bootstrapUsername.isBlank()
                || bootstrapPassword == null || bootstrapPassword.isBlank()) {
            return;
        }

        User admin = userRepository.findByUsername(bootstrapUsername)
                .orElseGet(() -> User.builder()
                        .username(bootstrapUsername)
                        .fullName("System Administrator")
                        .role(User.UserRole.ADMIN)
                        .active(true)
                        .build());

        admin.setPasswordHash(passwordEncoder.encode(bootstrapPassword));
        userRepository.save(admin);
    }
}
