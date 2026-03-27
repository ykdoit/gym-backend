package com.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gym.entity.CheckIn;
import com.gym.entity.MemberCourse;
import com.gym.entity.User;
import com.gym.mapper.CheckInMapper;
import com.gym.service.CheckInService;
import com.gym.service.MemberCourseService;
import com.gym.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
public class CheckInServiceImpl extends ServiceImpl<CheckInMapper, CheckIn> implements CheckInService {

    @Autowired
    private UserService userService;

    @Autowired
    private MemberCourseService memberCourseService;

    @Override
    public boolean checkIn(Long memberId, Long courseId) {
        User member = userService.getById(memberId);
        if (member == null) {
            return false;
        }

        CheckIn checkIn = new CheckIn();
        checkIn.setMemberId(memberId);
        checkIn.setMemberName(member.getRealName());
        checkIn.setCheckInTime(LocalDateTime.now());

        if (courseId != null) {
            // 课程签到：验证是否已预约该课程
            MemberCourse booking = memberCourseService.getOne(new LambdaQueryWrapper<MemberCourse>()
                    .eq(MemberCourse::getMemberId, memberId)
                    .eq(MemberCourse::getCourseId, courseId)
                    .ne(MemberCourse::getStatus, 3));  // 排除已取消的
            if (booking == null) {
                throw new RuntimeException("未预约该课程，无法签到");
            }

            // 基于预约记录的签到状态判断，避免取消重约后误判
            if (booking.getCheckIn() != null && booking.getCheckIn() == 1) {
                throw new RuntimeException("该课程已签到，请勿重复签到");
            }
            checkIn.setType(2);
            checkIn.setCourseId(courseId);

            // 同时更新预约记录的签到状态
            booking.setCheckIn(1);
            memberCourseService.updateById(booking);
        } else {
            // 普通签到：每天只能签到一次
            LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
            LocalDateTime endOfDay = LocalDate.now().atTime(LocalTime.MAX);
            long todayCount = count(new LambdaQueryWrapper<CheckIn>()
                    .eq(CheckIn::getMemberId, memberId)
                    .ge(CheckIn::getCheckInTime, startOfDay)
                    .le(CheckIn::getCheckInTime, endOfDay)
                    .isNull(CheckIn::getCourseId));
            if (todayCount > 0) {
                return false; // 今日已普通签到
            }
            checkIn.setType(1);
        }

        return save(checkIn);
    }

    @Override
    public Long getTodayCount() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(LocalTime.MAX);
        return count(new LambdaQueryWrapper<CheckIn>()
                .ge(CheckIn::getCheckInTime, startOfDay)
                .le(CheckIn::getCheckInTime, endOfDay));
    }
}
