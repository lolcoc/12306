package com.example.interfaces.auth.controller;

import com.example.common.base.Result;
import com.example.domain.auth.entity.User;
import com.example.domain.auth.service.AuthService;
import com.example.domain.auth.vo.TokenVO;
import com.example.interfaces.auth.dto.LoginRequest;
import com.example.interfaces.auth.dto.RegisterRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * @author lifei
 * @date 2026/3/17
 */
@Tag(name = "用户认证")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<TokenVO> login(@Valid @RequestBody LoginRequest request) {
        TokenVO tokenVO = authService.login(request.getUsername(), request.getPassword());
        return Result.success(tokenVO);
    }

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<User> register(@Valid @RequestBody RegisterRequest request) {
        User user = User.builder()
                .username(request.getUsername())
                .password(request.getPassword())
                .realName(request.getRealName())
                .idNumber(request.getIdNumber())
                .phone(request.getPhone())
                .email(request.getEmail())
                .build();

        User registeredUser = authService.register(user);
        return Result.success(registeredUser);
    }

    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader("Authorization") String token) {
        authService.logout(token);
        return Result.success();
    }

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/current")
    public Result<User> getCurrentUser(@RequestHeader("Authorization") String token) {
        User user = authService.getCurrentUser(token);
        return Result.success(user);
    }
}
