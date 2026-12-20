package com.liyong.luckydraw.amwayluckydraw.service;

import org.springframework.security.core.Authentication;

import java.util.List;

/**
 * JWT 服務介面，定義 Token 簽發、有效性驗證與轉換為 Spring Security 認證物件的契約。
 *
 * @author Lizuan
 * @date 2026/12/20
 * @time 下午 06:23
 */
public interface JwtService {

    /**
     * 驗證 JWT 簽章與到期時間是否有效。
     *
     * @param token JWT 字串
     * @return 有效回傳 {@code true}，無效或已過期回傳 {@code false}
     */
    boolean isValid(String token);

    /**
     * 解析 JWT 並建構對應的 Spring Security {@link Authentication}。
     *
     * @param token JWT 字串
     * @return 包含使用者主體與角色權限的認證物件
     */
    Authentication toAuthentication(String token);

    /**
     * 依使用者資訊與角色簽發 JWT Access Token。
     *
     * @param id         使用者主鍵 ID
     * @param username   登入帳號
     * @param roles      角色清單（可帶或不帶 {@code ROLE_} 前綴）
     * @param ttlSeconds Token 有效秒數
     * @return 壓縮後的 JWT 字串
     */
    String generateToken(Long id, String username, List<String> roles, long ttlSeconds);
}