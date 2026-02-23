package com.efficiency.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaCheckRole;
import com.efficiency.common.response.Result;
import com.efficiency.dto.request.LoginRequest;
import com.efficiency.dto.request.RegisterRequest;
import com.efficiency.dto.response.UserInfo;
import com.efficiency.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "用户管理")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public Result<UserService.LoginResult> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(userService.login(request));
    }

    @PostMapping("/register")
    @Operation(summary = "用户注册")
    public Result<UserService.LoginResult> register(@Valid @RequestBody RegisterRequest request) {
        return Result.success(userService.register(request));
    }

    @GetMapping("/info")
    @Operation(summary = "获取当前用户信息")
    public Result<UserInfo> getUserInfo() {
        return Result.success(userService.getCurrentUser());
    }

    @PutMapping("/update")
    @Operation(summary = "更新用户信息")
    public Result<UserInfo> updateUser(@RequestBody UserInfo userInfo) {
        return Result.success(userService.updateUserInfo(userInfo));
    }

    @PostMapping("/logout")
    @Operation(summary = "退出登录")
    public Result<Void> logout() {
        userService.logout();
        return Result.success();
    }

    @DeleteMapping("/{userId}")
    @Operation(summary = "删除用户")
    @SaCheckRole("admin")
    public Result<Void> deleteUser(@PathVariable String userId) {
        userService.deleteUser(userId);
        return Result.success();
    }

    @PostMapping("/kickout/{userId}")
    @Operation(summary = "踢人下线")
    @SaCheckPermission("user.kickout")
    public Result<Void> kickout(@PathVariable String userId) {
        userService.kickout(userId);
        return Result.success();
    }
}
