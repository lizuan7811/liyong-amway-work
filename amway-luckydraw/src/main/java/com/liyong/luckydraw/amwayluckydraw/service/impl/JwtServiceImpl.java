package com.liyong.luckydraw.amwayluckydraw.service.impl;

import com.liyong.luckydraw.amwayluckydraw.model.JwtPrincipal;
import com.liyong.luckydraw.amwayluckydraw.service.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;

/**
 * JWT 服務實作：負責簽發、驗證簽章與過期時間，並將 Token 轉換為 Spring Security 認證物件。
 *
 * @author Lizuan
 * @date 2026/12/20
 * @time 下午 06:23
 */
@Service
public class JwtServiceImpl implements JwtService {

    private final SecretKey signingKey;

    /**
     * 以設定檔的密鑰建立 HMAC-SHA 簽章金鑰（須滿足 RFC 7518 長度要求）。
     *
     * @param secret JWT 簽章密鑰字串
     */
    @Autowired
    public JwtServiceImpl(@Value("${app.jwt.secret}") String secret) {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * 驗簽並解析 JWT Payload Claims。
     *
     * @param token JWT 字串
     * @return 解析後的 Claims
     */
    public Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token).getPayload();
    }

    /**
     * 檢查 JWT 簽章與到期時間是否有效。
     *
     * @param token JWT 字串
     * @return 有效回傳 {@code true}，無效或已過期回傳 {@code false}
     */
    @Override
    public boolean isValid(String token) {
        try {
            Claims claims = parseClaims(token);
            Date expiration = claims.getExpiration();
            return expiration == null || expiration.after(new Date());

        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * 解析 JWT 並建構包含 {@link JwtPrincipal} 與角色權限的 {@link Authentication}。
     *
     * @param token JWT 字串
     * @return Spring Security 認證物件
     */
    @Override
    public Authentication toAuthentication(String token) {
        Claims claims = parseClaims(token);

        Long userId = Long.parseLong(claims.getSubject());
        String username = claims.get("username", String.class);

        @SuppressWarnings("unchecked")
        List<String> roles = (List<String>) claims.get("roles", List.class);

        List<SimpleGrantedAuthority> authorities = (roles == null ? List.<String>of() : roles).stream()
                .map(role -> role.startsWith("ROLE_") ? role : "ROLE_" + role)
                .map(SimpleGrantedAuthority::new)
                .toList();
        JwtPrincipal principal = new JwtPrincipal(userId, username, authorities);
        return new UsernamePasswordAuthenticationToken(principal, null, authorities);
    }

    /**
     * 簽發包含使用者 ID、帳號與角色清單的 JWT Access Token。
     *
     * @param userId     使用者主鍵 ID
     * @param username   登入帳號
     * @param roles      角色清單（可帶或不帶 {@code ROLE_} 前綴）
     * @param ttlSeconds Token 有效秒數
     * @return 壓縮後的 JWT 字串
     */
    @Override
    public String generateToken(Long userId, String username, List<String> roles, long ttlSeconds) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("username", username)
                .claim("roles", roles)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(ttlSeconds)))
                .signWith(signingKey)
                .compact();
    }

}