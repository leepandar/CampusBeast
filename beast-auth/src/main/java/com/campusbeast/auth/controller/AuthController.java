package com.campusbeast.auth.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.campusbeast.common.exception.BusinessException;
import com.campusbeast.common.feign.UserFeignClient;
import com.campusbeast.common.response.R;
import com.campusbeast.common.util.PasswordUtil;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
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
        if (userResponse.getCode() != 200 || userResponse.getData() == null) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        Map<String, Object> userData = (Map<String, Object>) userResponse.getData();
        String encodedPassword = (String) userData.get("password");
        
        if (!PasswordUtil.matches(request.getPassword(), encodedPassword)) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        StpUtil.login(request.getUsername());
        String token = StpUtil.getTokenValue();
        return R.success("登录成功", token);
    }

    @PostMapping("/register")
    public R<String> register(@RequestBody RegisterRequest request) {
        Map<String, Object> registerData = new HashMap<>();
        registerData.put("username", request.getUsername());
        registerData.put("password", request.getPassword());
        registerData.put("nickname", request.getNickname());
        registerData.put("phone", request.getPhone());
        registerData.put("userType", request.getUserType() != null ? request.getUserType() : "STUDENT");

        R<Object> result = userFeignClient.register(registerData);
        if (result.getCode() != 200) {
            throw new BusinessException(result.getCode(), result.getMessage());
        }

        // 注册成功后自动登录
        StpUtil.login(request.getUsername());
        String token = StpUtil.getTokenValue();
        return R.success("注册成功", token);
    }

    @PostMapping("/logout")
    public R<Void> logout() {
        StpUtil.logout();
        return R.success("退出成功");
    }

    @GetMapping("/info")
    public R<Map<String, Object>> info() {
        String loginId = (String) StpUtil.getLoginId();
        R<Object> userResponse = userFeignClient.getUserByUsername(loginId);
        if (userResponse.getCode() != 200 || userResponse.getData() == null) {
            throw new BusinessException(401, "用户信息获取失败");
        }
        Map<String, Object> userData = (Map<String, Object>) userResponse.getData();
        // 脱敏密码字段
        userData.remove("password");
        return R.success(userData);
    }

    @Data
    public static class LoginRequest {
        @NotBlank(message = "用户名不能为空")
        private String username;

        @NotBlank(message = "密码不能为空")
        private String password;
    }

    @Data
    public static class RegisterRequest {
        @NotBlank(message = "用户名不能为空")
        private String username;

        @NotBlank(message = "密码不能为空")
        private String password;

        @NotBlank(message = "昵称不能为空")
        private String nickname;

        private String phone;

        private String userType;
    }

}