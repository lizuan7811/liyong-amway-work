package com.liyong.luckydraw.amwayluckydraw.config;

import com.liyong.luckydraw.amwayluckydraw.database.entity.Users;
import com.liyong.luckydraw.amwayluckydraw.database.repo.UsersRepo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * @description: TODO
 * @author: Lizuan
 * @date: 2026/12/20
 * @time: 下午 10:52
 **/
@Profile("dev")
@Component
public class DevConfig {
    @Bean
    CommandLineRunner seedUsers(UsersRepo usersRepo, PasswordEncoder encoder) {
        return args -> {
            LocalDateTime now = LocalDateTime.now();
            if (usersRepo.findByUsername("user").isEmpty()) {
                usersRepo.save(Users.builder()
                        .username("user")
                        .passwordHash(encoder.encode("user123"))
                        .role("USER")
                        .createdAt(now)
                        .updatedAt(now)
                        .build());
            }
            if (usersRepo.findByUsername("admin").isEmpty()) {
                usersRepo.save(Users.builder()
                        .username("admin")
                        .passwordHash(encoder.encode("admin123"))
                        .role("ADMIN")
                        .createdAt(now)
                        .updatedAt(now)
                        .build());
            }
        };
    }
}
