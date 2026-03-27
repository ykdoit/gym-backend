package com.gym.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gym.entity.Notification;
import java.util.List;

public interface NotificationService extends IService<Notification> {
    List<Notification> getByUserId(Long userId);
    long countUnread(Long userId);
    void sendToUsers(List<Long> userIds, String title, String content);
    void sendCourseChangeNotification(Long courseId, String changeType, Object newData);
}
