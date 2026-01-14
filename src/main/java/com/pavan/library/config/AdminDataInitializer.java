package com.pavan.library.config;

import com.pavan.library.entity.Users;
import com.pavan.library.repository.UsersRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminDataInitializer {

    @Bean
    CommandLineRunner initAdminUser(
            UsersRepository usersRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {

            String adminEmail = "admin@library.com";

            // 🔍 Check if admin already exists
            Users existingAdmin = usersRepository.findByEmail(adminEmail);

            if (existingAdmin == null) {
                Users admin = new Users();
                admin.setName("Admin User");
                admin.setEmail(adminEmail);
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRole("ADMIN");
                admin.setMobile("9999999999");

                usersRepository.save(admin);

                System.out.println("✅ ADMIN user created successfully");
            } else {
                System.out.println("ℹ️ ADMIN user already exists");
            }
        };
    }
}
