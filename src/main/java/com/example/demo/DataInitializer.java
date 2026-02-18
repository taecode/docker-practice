package com.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // 기존 사용자 마이그레이션: role/provider 빈 값 보정
        userRepository.findAll().forEach(u -> {
            boolean changed = false;
            if (u.getRole() == null || u.getRole().isEmpty()) {
                u.setRole("USER");
                changed = true;
            }
            if (u.getProvider() == null || u.getProvider().isEmpty()) {
                u.setProvider("LOCAL");
                changed = true;
            }
            if (changed) {
                userRepository.save(u);
            }
        });

        // gitae 관리자 계정 보장
        userRepository.findByUsername("gitae").ifPresentOrElse(
            existing -> {
                boolean changed = false;
                if (!"ADMIN".equals(existing.getRole())) {
                    existing.setRole("ADMIN");
                    changed = true;
                }
                if (!"LOCAL".equals(existing.getProvider())) {
                    existing.setProvider("LOCAL");
                    changed = true;
                }
                if (existing.getPassword() == null
                        || !passwordEncoder.matches("gitae1234", existing.getPassword())) {
                    existing.setPassword(passwordEncoder.encode("gitae1234"));
                    changed = true;
                }
                if (changed) {
                    userRepository.save(existing);
                    System.out.println("[DataInitializer] Admin user 'gitae' updated.");
                }
            },
            () -> {
                User admin = new User();
                admin.setUsername("gitae");
                admin.setEmail("gitae@admin.local");
                admin.setPassword(passwordEncoder.encode("gitae1234"));
                admin.setRole("ADMIN");
                admin.setProvider("LOCAL");
                userRepository.save(admin);
                System.out.println("[DataInitializer] Admin user 'gitae' created.");
            }
        );
    }
}
