package com.liyong.luckydraw.amwayluckydraw.model;

import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

/**
 * JWT 驗證通過後存放於 SecurityContext 的主體資訊。
 *
 * @param userId      使用者主鍵 ID
 * @param userName    登入帳號
 * @param authorities 使用者角色與權限集合
 * @author Lizuan
 * @date 2026/12/20
 * @time 下午 06:48
 */
public record JwtPrincipal(
        Long userId,
        String userName,
        Collection<? extends GrantedAuthority> authorities
) {
}