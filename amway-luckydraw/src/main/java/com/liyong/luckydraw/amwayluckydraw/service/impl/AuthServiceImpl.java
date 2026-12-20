package com.liyong.luckydraw.amwayluckydraw.service.impl;

import com.liyong.luckydraw.amwayluckydraw.controller.form.LoginResponse;
import com.liyong.luckydraw.amwayluckydraw.database.entity.Users;
import com.liyong.luckydraw.amwayluckydraw.database.repo.UsersRepo;
import com.liyong.luckydraw.amwayluckydraw.service.AuthService;
import com.liyong.luckydraw.amwayluckydraw.service.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * 認證服務實作：驗證帳號密碼、查詢使用者角色並簽發 JWT Access Token。
 *
 * @author Lizuan
 * @date 2026/12/20
 * @time 下午 07:10
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UsersRepo usersRepo;
    private final JwtService jwtService;
    private final long expiresInSeconds;

    /**
     * 建立認證服務實例並注入 JWT 過期秒數設定。
     *
     * @param authenticationManager Spring Security 認證管理器
     * @param usersRepo             使用者資料存取介面
     * @param jwtService            JWT 簽發與解析服務
     * @param expiresInSeconds1     Token 有效秒數（預設 3600 秒）
     */
    @Autowired
    public AuthServiceImpl(AuthenticationManager authenticationManager, UsersRepo usersRepo, JwtService jwtService,
                           @Value("${app.jwt.expires-in-seconds:3600}") long expiresInSeconds1) {
        this.authenticationManager = authenticationManager;
        this.usersRepo = usersRepo;
        this.jwtService = jwtService;
        this.expiresInSeconds = expiresInSeconds1;
    }

    /**
     * 驗證使用者帳密並回傳 Bearer JWT 登入資訊。
     *
     * @param username 登入帳號（不可為 null）
     * @param pawd     登入密碼（不可為 null）
     * @return 包含 token 類型、access token 與過期秒數的登入回應
     */
    @Override
    public LoginResponse authenticate(String username, String pawd) {
        String checkedUserName = Objects.requireNonNull(username, "username must not be null");
        String checkedPawd = Objects.requireNonNull(pawd, "password must not be null");

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(checkedUserName, checkedPawd)
        );

        Users user = usersRepo.findByUsername(checkedUserName)
                .orElseThrow(() -> new UsernameNotFoundException("User not found."));

        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).filter(Objects::nonNull)
                .filter(auth -> auth.startsWith("ROLE_"))
                .map(r -> r.startsWith("ROLE_") ? r.substring(5) : r)
                .distinct()
                .toList();

        String token = jwtService.generateToken(user.getId(), user.getUsername(), roles, expiresInSeconds);

        return new LoginResponse("Bearer", token, expiresInSeconds);
    }
}