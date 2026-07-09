package com.campusbeast.user.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campusbeast.common.exception.BusinessException;
import com.campusbeast.common.response.R;
import com.campusbeast.common.util.PasswordUtil;
import com.campusbeast.user.entity.User;
import com.campusbeast.user.service.UserService;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/list")
    public R<Page<User>> list(Page<User> page, String nickname) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (nickname != null && !nickname.isEmpty()) {
            wrapper.like(User::getNickname, nickname);
        }
        wrapper.eq(User::getDeleted, 0);
        Page<User> result = userService.page(page, wrapper);
        return R.success(result);
    }

    @GetMapping("/{id}")
    public R<User> getById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        user.setPassword(null);
        return R.success(user);
    }

    @GetMapping("/username/{username}")
    public R<User> getByUsername(@PathVariable String username) {
        User user = userService.getByUsername(username);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        user.setPassword(null);
        return R.success(user);
    }

    /**
     * 内部接口：返回包含密码的用户信息（仅服务间调用）
     */
    @GetMapping("/internal/username/{username}")
    public R<User> internalGetByUsername(@PathVariable String username) {
        User user = userService.getByUsername(username);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return R.success(user);
    }

    @PostMapping
    public R<User> create(@Validated @RequestBody CreateRequest request) {
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(PasswordUtil.encrypt(request.getPassword()));
        user.setNickname(request.getNickname());
        user.setPhone(request.getPhone());
        user.setUserType(request.getUserType());
        user.setStatus(1);
        userService.save(user);
        return R.success("创建成功", user);
    }

    @PostMapping("/register")
    public R<User> register(@RequestBody CreateRequest request) {
        // 检查用户名是否已存在
        User existing = userService.getByUsername(request.getUsername());
        if (existing != null) {
            throw new BusinessException(400, "用户名已存在");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(PasswordUtil.encrypt(request.getPassword()));
        user.setNickname(request.getNickname());
        user.setPhone(request.getPhone());
        user.setUserType(request.getUserType() != null ? request.getUserType() : "STUDENT");
        user.setStatus(1);
        userService.save(user);
        return R.success("注册成功", user);
    }

    @PutMapping("/{id}")
    public R<User> update(@PathVariable Long id, @RequestBody UpdateRequest request) {
        User user = userService.getById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        if (request.getNickname() != null) {
            user.setNickname(request.getNickname());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getAvatar() != null) {
            user.setAvatar(request.getAvatar());
        }
        if (request.getStatus() != null) {
            user.setStatus(request.getStatus());
        }
        userService.updateById(user);
        return R.success("更新成功", user);
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        userService.removeById(id);
        return R.success("删除成功");
    }

    @Data
    public static class CreateRequest {
        @NotBlank(message = "用户名不能为空")
        private String username;

        @NotBlank(message = "密码不能为空")
        private String password;

        @NotBlank(message = "昵称不能为空")
        private String nickname;

        private String phone;

        private String userType;
    }

    @Data
    public static class UpdateRequest {
        private String nickname;
        private String phone;
        private String avatar;
        private Integer status;
    }

}