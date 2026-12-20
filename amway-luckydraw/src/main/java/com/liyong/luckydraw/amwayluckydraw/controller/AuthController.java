package com.liyong.luckydraw.amwayluckydraw.controller;

import com.liyong.luckydraw.amwayluckydraw.controller.form.LoginRequest;
import com.liyong.luckydraw.amwayluckydraw.controller.form.LoginResponse;
import com.liyong.luckydraw.amwayluckydraw.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @description: 認證與登入 API
 * @author: Lizuan
 * @date: 2026/12/19
 * @time: 下午 10:10
 **/
@Tag(name = "Authentication API", description = "登入並取得 JWT Token")
@RequestMapping("/api/auth")
@RestController
public class AuthController {

    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(
            summary = "帳號登入",
            description = "驗證帳號密碼後回傳 JWT Access Token"
    )
    @SecurityRequirements // 登入端點不需要 Bearer Token
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "登入成功",
                    content = @Content(schema = @Schema(implementation = LoginResponse.class))),
            @ApiResponse(responseCode = "400", description = "請求格式或驗證失敗", content = @Content),
            @ApiResponse(responseCode = "401", description = "帳號或密碼錯誤", content = @Content)
    })
    @PostMapping(value = "/login")
    public ResponseEntity<LoginResponse> login(@Validated @RequestBody LoginRequest request) {
        LoginResponse loginResponse = authService.authenticate(request.getUserNmae(), request.getPaswd());
        return ResponseEntity.ok().body(loginResponse);
    }
}