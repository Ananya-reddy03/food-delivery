package com.foodapp.backend.config;


import com.foodapp.backend.entity.Role;
import com.foodapp.backend.entity.User;
import com.foodapp.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class SuperAdminSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        String email = "superadmin@gmail.com";

        if (userRepository.existsByEmail(email)) {
            System.out.println("Super admin already exists");
            return;
        }

        User user = User.builder()
                .username("superadmin")
                .email(email)
                .password(passwordEncoder.encode("Admin@123"))
                .role(Role.SUPER_ADMIN)
                .isActive(true)
                .build();

        userRepository.save(user);

        System.out.println("Default Super Admin Created");
    }
}