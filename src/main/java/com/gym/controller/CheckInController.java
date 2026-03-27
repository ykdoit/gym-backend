package com.gym.controller;

import com.gym.common.RequireRole;
import com.gym.common.Result;
import com.gym.common.UserContext;
import com.gym.entity.User;
import com.gym.service.CheckInService;
import com.gym.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/check-ins")
public class CheckInController {

    @Autowired
    private CheckInService checkInService;

    @Autowired
    private UserService userService;

    /**
     * 签到 - 会员只能签自己的到
     */
    @PostMapping
    @RequireRole({3, 1})
    public Result<Void> checkIn(@RequestBody Map<String, Long> params) {
        // 直接从 token 获取当前用户 ID，不信任前端传的 memberId
        Long memberId = UserContext.getCurrentUserId();
        if (memberId == null) {
            return Result.error(401, "用户信息获取失败，请重新登录");
        }
        Long courseId = params.get("courseId");

        User member = userService.getById(memberId);
        if (member == null) {
            return Result.error(400, "会员不存在");
        }

        try {
            boolean success = checkInService.checkIn(memberId, courseId);
            if (!success) {
                return Result.error(400, courseId != null ? "签到失败" : "今日已签到，请勿重复签到");
            }
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
        return Result.success(null, "签到成功");
    }
}
