package com.liyong.luckydraw.amwayluckydraw.service.impl;

import com.liyong.luckydraw.amwayluckydraw.database.entity.Users;
import com.liyong.luckydraw.amwayluckydraw.database.repo.UsersRepo;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Spring Security 使用者載入服務：依帳號查詢資料庫並組裝角色權限。
 *
 * @author Lizuan
 * @date 2026/12/20
 * @time 下午 06:56
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UsersRepo usersRepo;

    public CustomUserDetailsService(UsersRepo usersRepo) {
        this.usersRepo = usersRepo;
    }

    /**
     * 依登入帳號載入認證用 {@link UserDetails}。
     *
     * @param username 登入帳號
     * @return 包含密碼雜湊與正規化 {@code ROLE_} 權限的使用者資訊
     * @throws UsernameNotFoundException 查無對應使用者時拋出
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Users user = usersRepo.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        String rawRole = user.getRole();
        String normalizedRole = (rawRole == null || rawRole.isBlank()) ? "USER" : rawRole.trim().toUpperCase();
        String authority = normalizedRole.startsWith("ROLE_") ? normalizedRole : "ROLE_" + normalizedRole;

        return User.withUsername(user.getUsername())
                .password(user.getPasswordHash())
                .authorities(authority)
                .build();
    }
}