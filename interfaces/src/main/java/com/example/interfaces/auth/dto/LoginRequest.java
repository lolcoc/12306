package com.example.interfaces.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @author lifei
 * @date 2026/3/17
 */
@Data
public class LoginRequest {
    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;
}
