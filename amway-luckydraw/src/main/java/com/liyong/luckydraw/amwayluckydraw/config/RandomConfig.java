package com.liyong.luckydraw.amwayluckydraw.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.security.SecureRandom;
import java.util.function.IntSupplier;

// 2. config，正式環境給 SecureRandom
@Configuration
public class RandomConfig {
    @Bean
    public IntSupplier drawRandomSupplier() {
        SecureRandom secureRandom = new SecureRandom();
        return () -> secureRandom.nextInt(10_000);
    }
}