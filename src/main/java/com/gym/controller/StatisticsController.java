package com.gym.controller;

import com.gym.common.RequireRole;
import com.gym.common.Result;
import com.gym.common.UserContext;
import com.gym.service.MemberCourseService;
import com.gym.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private UserService userService;

    @Autowired
    private MemberCourseService memberCourseService;

    @Autowired
    private com.gym.service.CourseService courseService;

    @Autowired
    private com.gym.service.CheckInService checkInService;

    /**
     * 获取统计数据 - 仅管理员可访问
     */
    @GetMapping
    @RequireRole({3})
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> data = new HashMap<>();

        // 会员数量
        long memberCount = userService.count(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.gym.entity.User>()
                .eq(com.gym.entity.User::getRole, 1)
        );
        data.put("memberCount", memberCount);

        // 教练数量
        long coachCount = userService.count(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.gym.entity.User>()
                .eq(com.gym.entity.User::getRole, 2)
        );
        data.put("coachCount", coachCount);

        // 今日签到
        long todayCheckIn = checkInService.count(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.gym.entity.CheckIn>()
                .ge(com.gym.entity.CheckIn::getCheckInTime, java.time.LocalDate.now().atStartOfDay())
        );
        data.put("todayCheckIn", todayCheckIn);

        // 本月课程数量
        long courseCount = courseService.count(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.gym.entity.Course>()
                .ge(com.gym.entity.Course::getDate, java.time.LocalDate.now().withDayOfMonth(1))
        );
        data.put("courseCount", courseCount);

        // 本月营收
        Long monthRevenue = memberCourseService.getMonthRevenue();
        data.put("monthRevenue", monthRevenue);

        // 热门课程
        data.put("hotCourses", memberCourseService.getHotCourses());

        // 会员增长趋势
        data.put("memberTrend", userService.getMemberTrend());

        // 营收趋势
        data.put("revenueTrend", memberCourseService.getRevenueTrend());

        return Result.success(data);
    }

    /**
     * 获取教练的学生列表 - 教练可访问
     */
    @GetMapping("/coach/{coachId}/students")
    @RequireRole({3, 2})
    public Result<?> getCoachStudents(
            @PathVariable Long coachId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        // 教练只能查看自己的学生
        if (UserContext.isCoach() && !coachId.equals(UserContext.getCurrentUserId())) {
            return Result.error(403, "无权查看其他教练的学生");
        }
        // 查询该教练所有课程的预约学员记录
        List<Long> courseIds = courseService.list(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.gym.entity.Course>()
                .eq(com.gym.entity.Course::getCoachId, coachId)
        ).stream().map(com.gym.entity.Course::getId).collect(java.util.stream.Collectors.toList());

        if (courseIds.isEmpty()) {
            return Result.success(com.gym.common.PageResult.of(List.of(), 0L));
        }

        com.baomidou.mybatisplus.extension.plugins.pagination.Page<com.gym.entity.MemberCourse> pageResult =
            memberCourseService.page(
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size),
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.gym.entity.MemberCourse>()
                    .in(com.gym.entity.MemberCourse::getCourseId, courseIds)
                    .ne(com.gym.entity.MemberCourse::getStatus, 3)
                    .orderByDesc(com.gym.entity.MemberCourse::getCreateTime)
            );

        return Result.success(com.gym.common.PageResult.of(pageResult.getRecords(), pageResult.getTotal()));
    }
}