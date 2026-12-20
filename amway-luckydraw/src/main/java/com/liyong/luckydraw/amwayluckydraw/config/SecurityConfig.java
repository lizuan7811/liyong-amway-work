package com.liyong.luckydraw.amwayluckydraw.config;

import com.liyong.luckydraw.amwayluckydraw.filter.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security 設定類別：採用無狀態 JWT 驗證、路徑角色控管、Swagger 放行與密碼雜湊器。
 *
 * @author Lizuan
 * @date 2026/12/20
 * @time 下午 06:12
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    /**
     * 建立 HTTP 安全過濾鏈，停用 CSRF 與 Session，並於帳密驗證前掛載 JWT 過濾器。
     *
     * @param http                 Spring Security HTTP 設定建構器
     * @param jwtAuthenticationFilter 解析並驗證 Bearer Token 的自訂過濾器
     * @return 設定完成的安全過濾鏈
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JwtAuthenticationFilter jwtAuthenticationFilter) {
        return http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/auth/**",
                                "/actuator/health",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()
                        .requestMatchers("/api/manager/**").hasRole("ADMIN")
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    /**
     * 提供 BCrypt 密碼編碼器，供登入驗證與密碼雜湊比對使用。
     *
     * @return {@link BCryptPasswordEncoder} 實例
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 匯出 Spring Security 的 {@link AuthenticationManager} 供認證服務呼叫。
     *
     * @param authenticationConfiguration 認證組態來源
     * @return 認證管理器實例
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) {
        return authenticationConfiguration.getAuthenticationManager();
    }
}