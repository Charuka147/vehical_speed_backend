package com.vehiclespeed.config;

import com.vehiclespeed.entity.User;
import com.vehiclespeed.entity.enums.Role;
import com.vehiclespeed.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .username("admin")
                    .email("admin@vehiclespeed.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .enabled(true)
                    .build();
            userRepository.save(admin);
            log.info("Default admin user created: admin / admin123");
        }

        if (!userRepository.existsByUsername("demo")) {
            User demo = User.builder()
                    .username("demo")
                    .email("demo@vehiclespeed.com")
                    .password(passwordEncoder.encode("demo123"))
                    .role(Role.USER)
                    .enabled(true)
                    .build();
            userRepository.save(demo);
            log.info("Default demo user created: demo / demo123");
        }
    }
}
