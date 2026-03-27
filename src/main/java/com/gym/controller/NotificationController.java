package com.gym.controller;

import com.gym.common.RequireRole;
import com.gym.common.Result;
import com.gym.common.UserContext;
import com.gym.entity.Notification;
import com.gym.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    /**
     * 获取通知列表 - 用户只能查看自己的通知
     */
    @GetMapping
    @RequireRole({3, 1, 2})
    public Result<List<Notification>> list() {
        Long userId = UserContext.getCurrentUserId();
        List<Notification> list = notificationService.list(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .orderByDesc(Notification::getCreateTime)
        );
        return Result.success(list);
    }

    /**
     * 获取未读数量 - 用户只能查看自己的
     */
    @GetMapping("/unread-count")
    @RequireRole({3, 1, 2})
    public Result<Long> getUnreadCount() {
        Long userId = UserContext.getCurrentUserId();
        long count = notificationService.count(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, 0)
        );
        return Result.success(count);
    }

    /**
     * 标记单条已读 - 用户只能标记自己的通知
     */
    @PutMapping("/{id}/read")
    @RequireRole({3, 1, 2})
    public Result<Void> markRead(@PathVariable Long id) {
        Notification notification = notificationService.getById(id);
        if (notification == null) {
            return Result.error(404, "通知不存在");
        }
        
        // 只能标记自己的通知
        if (!notification.getUserId().equals(UserContext.getCurrentUserId())) {
            return Result.error(403, "无权操作");
        }
        
        notification.setIsRead(1);
        notificationService.updateById(notification);
        return Result.success(null, "已标记为已读");
    }

    /**
     * 全部标记已读 - 用户只能操作自己的
     */
    @PutMapping("/read-all")
    @RequireRole({3, 1, 2})
    public Result<Void> markAllRead() {
        Long userId = UserContext.getCurrentUserId();
        notificationService.update(
            null,
            new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, 0)
                .set(Notification::getIsRead, 1)
        );
        return Result.success(null, "已全部标记为已读");
    }
}