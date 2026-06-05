package com.hanfu.controller;
import cn.dev33.satoken.stp.StpUtil;
import com.hanfu.common.Result;
import com.hanfu.entity.User;
import com.hanfu.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestParam String username, @RequestParam String password) {
        try {
            // 1. 验证用户名和密码
            User user = userService.login(username, password);
            if (user == null) {
                return Result.error("用户名或密码错误");
            }

            // 2. 生成token
            StpUtil.login(user.getId());
            String token = StpUtil.getTokenValue();
            StpUtil.getSession().set("role", user.getRole());
            StpUtil.getSession().set("user", user);

            // 3. 构建返回数据
            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("user", user);

            return Result.success(data);
        } catch (Exception e) {
            return Result.error("登录失败：" + e.getMessage());
        }
    }

    @PostMapping("/register")
    public Result<Void> register(@RequestBody User user) {
        try {
            userService.register(user);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        try {
            StpUtil.logout();
            return Result.success();
        } catch (Exception e) {
            return Result.error("登出失败：" + e.getMessage());
        }
    }

    @PostMapping("/updatePassword")
    public Result<Void> updatePassword(@RequestBody Map<String, String> params) {
        try {
            String oldPassword = params.get("oldPassword");
            String newPassword = params.get("newPassword");
            
            if (oldPassword == null || newPassword == null) {
                return Result.error("原密码和新密码不能为空");
            }
            
            User currentUser = userService.getCurrentUser();
            userService.updatePassword(currentUser.getId(), oldPassword, newPassword);
            StpUtil.logout();
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/status")
    public Result<?> checkLoginStatus() {
        try {
            // 检查是否登录
            if (!StpUtil.isLogin()) {
                return Result.error(401, "未登录");
            }

            // 获取当前登录用户ID
            Long userId = StpUtil.getLoginIdAsLong();
            
            // 获取用户信息
            User user = userService.getById(userId);
            if (user == null) {
                return Result.error(401, "用户不存在");
            }

            // 返回用户信息（不包含敏感信息）
            User userInfo = new User();
            userInfo.setId(user.getId());
            userInfo.setUsername(user.getUsername());
            userInfo.setNickname(user.getNickname());
            userInfo.setRole(user.getRole());
            userInfo.setAvatar(user.getAvatar());

            return Result.success(userInfo);
        } catch (Exception e) {
            log.error("检查登录状态失败", e);
            return Result.error(500, "检查登录状态失败");
        }
    }
} 