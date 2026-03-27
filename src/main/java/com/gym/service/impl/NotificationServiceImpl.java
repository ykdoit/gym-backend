package com.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gym.entity.MemberCourse;
import com.gym.entity.Notification;
import com.gym.mapper.MemberCourseMapper;
import com.gym.mapper.NotificationMapper;
import com.gym.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationServiceImpl extends ServiceImpl<NotificationMapper, Notification> implements NotificationService {

    @Autowired
    private MemberCourseMapper memberCourseMapper;

    @Override
    public List<Notification> getByUserId(Long userId) {
        return list(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .orderByDesc(Notification::getCreateTime));
    }

    @Override
    public long countUnread(Long userId) {
        return count(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, 0));
    }

    @Override
    public void sendToUsers(List<Long> userIds, String title, String content) {
        List<Notification> notifications = userIds.stream().map(uid -> {
            Notification n = new Notification();
            n.setUserId(uid);
            n.setTitle(title);
            n.setContent(content);
            n.setIsRead(0);
            return n;
        }).collect(Collectors.toList());
        saveBatch(notifications);
    }

    @Override
    public void sendCourseChangeNotification(Long courseId, String changeType, Object newData) {
        List<MemberCourse> enrolled = memberCourseMapper.selectList(
                new LambdaQueryWrapper<MemberCourse>()
                        .eq(MemberCourse::getCourseId, courseId)
                        .eq(MemberCourse::getStatus, 1));
        if (enrolled.isEmpty()) return;

        List<Long> memberIds = enrolled.stream()
                .map(MemberCourse::getMemberId)
                .distinct()
                .collect(Collectors.toList());

        String title = "课程调整通知";
        String content = "time".equals(changeType) ? "您预约的课程时间已调整，请及时查看最新课程信息。"
                : "您预约的课程地点已调整，请及时查看最新课程信息。";
        sendToUsers(memberIds, title, content);
    }
}
