package com.campusbeast.auth.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.campusbeast.common.exception.BusinessException;
import com.campusbeast.common.feign.UserFeignClient;
import com.campusbeast.common.response.R;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserFeignClient userFeignClient;

    public AuthController(UserFeignClient userFeignClient) {
        this.userFeignClient = userFeignClient;
    }

    @PostMapping("/login")
    public R<String> login(@RequestBody LoginRequest request) {
        R<Object> userResponse = userFeignClient.getUserByUsername(request.getUsername());
        if (userResponse.getCode() != 200) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        StpUtil.login(request.getUsername());
        String token = StpUtil.getTokenValue();
        return R.success("登录成功", token);
    }

    @PostMapping("/logout")
    public R<Void> logout() {
        StpUtil.logout();
        return R.success("退出成功");
    }

    @Data
    public static class LoginRequest {
        @NotBlank(message = "用户名不能为空")
        private String username;

        @NotBlank(message = "密码不能为空")
        private String password;
    }

}