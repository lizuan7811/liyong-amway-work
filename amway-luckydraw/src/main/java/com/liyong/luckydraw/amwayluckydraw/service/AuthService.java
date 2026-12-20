package com.liyong.luckydraw.amwayluckydraw.service;

import com.liyong.luckydraw.amwayluckydraw.controller.form.LoginResponse;

/**
 * 認證服務介面，定義使用者帳密驗證與簽發登入憑證的契約。
 *
 * @author Lizuan
 * @date 2026/12/20
 * @time 下午 07:06
 */
public interface AuthService {

    /**
     * 驗證使用者帳號與密碼，通過後回傳登入回應與 Access Token。
     *
     * @param username 登入帳號
     * @param pawd     登入密碼
     * @return 包含 Token 類型、憑證內容與有效秒數的登入回應
     */
    LoginResponse authenticate(String username, String pawd);
}