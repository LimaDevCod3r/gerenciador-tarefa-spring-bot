package com.limadevcoder.task_manager_api.config;

import com.limadevcoder.task_manager_api.domain.enums.Role;
import com.limadevcoder.task_manager_api.domain.model.User;
import com.limadevcoder.task_manager_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByUsername("senior_admin")) {
            var senior = User.builder()
                    .username("senior_admin")
                    .email("senior@taskmanager.com")
                    .password(passwordEncoder.encode("123456"))
                    .role(Role.SENIOR)
                    .enabled(true)
                    .build();

            userRepository.save(senior);
            System.out.println(">>> Senior user created: senior_admin / 123456");
        }
    }
}