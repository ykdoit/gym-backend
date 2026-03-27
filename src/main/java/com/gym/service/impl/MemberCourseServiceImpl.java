package com.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gym.entity.Course;
import com.gym.entity.MemberCourse;
import com.gym.entity.User;
import com.gym.mapper.MemberCourseMapper;
import com.gym.service.CourseService;
import com.gym.service.MemberCourseService;
import com.gym.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MemberCourseServiceImpl extends ServiceImpl<MemberCourseMapper, MemberCourse> implements MemberCourseService {

    @Autowired
    private CourseService courseService;

    @Autowired
    private UserService userService;

    @Override
    public List<MemberCourse> getByMemberId(Long memberId) {
        return list(new LambdaQueryWrapper<MemberCourse>()
                .eq(MemberCourse::getMemberId, memberId)
                .orderByDesc(MemberCourse::getCreateTime));
    }

    @Override
    public List<MemberCourse> getByCourseId(Long courseId) {
        return list(new LambdaQueryWrapper<MemberCourse>()
                .eq(MemberCourse::getCourseId, courseId)
                .ne(MemberCourse::getStatus, 3));
    }

    @Override
    @Transactional
    public boolean enroll(Long memberId, Long courseId) {
        // 1. 检查会员
        User member = userService.getById(memberId);
        if (member == null) {
            throw new RuntimeException("会员不存在");
        }
        if (member.getStatus() == null || member.getStatus() != 1) {
            throw new RuntimeException("会员状态异常，无法预约");
        }
        if (member.getExpireDate() != null && member.getExpireDate().isBefore(LocalDate.now())) {
            throw new RuntimeException("会员已过期，请先续费");
        }

        // 2. 检查课程
        Course course = courseService.getById(courseId);
        if (course == null) {
            throw new RuntimeException("课程不存在");
        }
        if (course.getStatus() == null || course.getStatus() != 1) {
            throw new RuntimeException("课程状态异常，无法预约");
        }
        if (course.getDate() != null && course.getDate().isBefore(LocalDate.now())) {
            throw new RuntimeException("课程已结束，无法预约");
        }
        if (course.getEnrolled() >= course.getCapacity()) {
            throw new RuntimeException("课程已满，无法预约");
        }

        // 3. 检查是否已经预约过该课程(包括未取消的预约)
        long existingBookings = count(new LambdaQueryWrapper<MemberCourse>()
                .eq(MemberCourse::getMemberId, memberId)
                .eq(MemberCourse::getCourseId, courseId)
                .ne(MemberCourse::getStatus, 3)); // 排除已取消的预约

        if (existingBookings > 0) {
            throw new RuntimeException("您已经预约过该课程，不能重复预约");
        }

        // 4. 创建预约记录
        MemberCourse record = new MemberCourse();
        record.setMemberId(memberId);
        record.setMemberName(member.getRealName());
        record.setCourseId(courseId);
        record.setCourseName(course.getName());
        record.setDate(course.getDate());
        record.setTime(course.getTime());
        record.setStatus(1);
        record.setCheckIn(0);

        boolean saved = save(record);
        if (saved) {
            course.setEnrolled(course.getEnrolled() + 1);
            courseService.updateById(course);
        }
        return saved;
    }

    @Override
    @Transactional
    public boolean cancel(Long recordId) {
        MemberCourse record = getById(recordId);
        if (record == null || record.getStatus() == 3) {
            return false;
        }

        // 已签到的课程不能取消预约
        if (record.getCheckIn() != null && record.getCheckIn() == 1) {
            throw new RuntimeException("已签到的课程不能取消预约");
        }

        record.setStatus(3);
        boolean updated = updateById(record);

        if (updated) {
            Course course = courseService.getById(record.getCourseId());
            if (course != null && course.getEnrolled() > 0) {
                course.setEnrolled(course.getEnrolled() - 1);
                courseService.updateById(course);
            }
        }
        return updated;
    }

    @Override
    public boolean checkInCourse(Long recordId) {
        MemberCourse record = getById(recordId);
        if (record == null) {
            return false;
        }
        record.setCheckIn(1);
        return updateById(record);
    }

    @Override
    public Long getMonthRevenue() {
        // 计算本月营收
        // 这里假设每次课程预约产生100元收入（实际应该根据业务逻辑计算）
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime monthEnd = LocalDate.now().plusMonths(1).withDayOfMonth(1).atStartOfDay();

        Long courseCount = count(new LambdaQueryWrapper<MemberCourse>()
                .ge(MemberCourse::getCreateTime, monthStart)
                .lt(MemberCourse::getCreateTime, monthEnd)
                .ne(MemberCourse::getStatus, 3)); // 排除已取消的

        // 假设每节课100元
        return courseCount * 100;
    }

    @Override
    public List<Map<String, Object>> getRevenueTrend() {
        List<Map<String, Object>> trend = new ArrayList<>();
        LocalDate now = LocalDate.now();

        // 统计最近6个月的营收趋势
        for (int i = 5; i >= 0; i--) {
            LocalDate monthStart = now.minusMonths(i).withDayOfMonth(1);
            LocalDate monthEnd = monthStart.plusMonths(1).minusDays(1);

            Long courseCount = count(new LambdaQueryWrapper<MemberCourse>()
                    .ge(MemberCourse::getCreateTime, monthStart.atStartOfDay())
                    .le(MemberCourse::getCreateTime, monthEnd.atTime(23, 59, 59))
                    .ne(MemberCourse::getStatus, 3));

            Map<String, Object> item = new HashMap<>();
            item.put("month", monthStart.format(DateTimeFormatter.ofPattern("M月")));
            item.put("revenue", courseCount * 100);
            trend.add(item);
        }

        return trend;
    }

    @Override
    public List<Map<String, Object>> getHotCourses() {
        // 统计热门课程（按预约人数排序）
        List<Map<String, Object>> hotCourses = new ArrayList<>();

        // 按课程分组统计预约数，排除已取消的
        list(new LambdaQueryWrapper<MemberCourse>()
                .ne(MemberCourse::getStatus, 3))
            .stream()
            .collect(java.util.stream.Collectors.groupingBy(
                MemberCourse::getCourseId,
                java.util.stream.Collectors.counting()
            ))
            .entrySet().stream()
            .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
            .limit(5)
            .forEach(e -> {
                Map<String, Object> item = new HashMap<>();
                Course course = courseService.getById(e.getKey());
                if (course != null) {
                    item.put("name", course.getName());
                    item.put("count", e.getValue());
                    hotCourses.add(item);
                }
            });

        return hotCourses;
    }
}
