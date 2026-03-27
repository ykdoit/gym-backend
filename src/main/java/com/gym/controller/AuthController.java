package com.gym.controller;

import com.gym.common.RequireRole;
import com.gym.common.Result;
import com.gym.common.UserContext;
import com.gym.entity.User;
import com.gym.service.UserService;
import com.gym.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");

        User user = userService.login(username, password);
        if (user == null) {
            return Result.error(401, "账号或密码错误");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        Map<String, Object> userInfo = buildUserInfo(user);

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userInfo", userInfo);

        return Result.success(data, "登录成功");
    }

    /**
     * 获取当前用户信息 - 所有登录用户可访问
     */
    @GetMapping("/info")
    @RequireRole({3, 1, 2})
    public Result<Map<String, Object>> getUserInfo() {
        Long userId = UserContext.getCurrentUserId();
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error(404, "用户不存在");
        }
        return Result.success(buildUserInfo(user));
    }

    private Map<String, Object> buildUserInfo(User user) {
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("realName", user.getRealName());
        userInfo.put("phone", user.getPhone());
        userInfo.put("role", user.getRole());
        userInfo.put("avatar", user.getAvatar());
        userInfo.put("status", user.getStatus());

        if (user.getRole() == 1) {
            userInfo.put("memberCard", user.getMemberCard());
            userInfo.put("expireDate", user.getExpireDate());
            userInfo.put("courseCount", user.getCourseCount());
        } else if (user.getRole() == 2) {
            userInfo.put("specialty", user.getSpecialty());
            userInfo.put("intro", user.getIntro());
        }
        return userInfo;
    }
}