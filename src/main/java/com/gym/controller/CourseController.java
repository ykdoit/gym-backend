package com.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.PageResult;
import com.gym.common.RequireRole;
import com.gym.common.Result;
import com.gym.common.UserContext;
import com.gym.entity.Course;
import com.gym.entity.User;
import com.gym.service.CourseService;
import com.gym.service.MemberCourseService;
import com.gym.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private UserService userService;

    @Autowired
    private MemberCourseService memberCourseService;

    @Autowired
    private com.gym.service.NotificationService notificationService;

    /**
     * 获取课程列表 - 管理员可看全部，教练只能看自己的，会员看可预约的
     */
    @GetMapping
    @RequireRole({3, 2, 1})
    public Result<PageResult<Course>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long coachId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String dateStart,
            @RequestParam(required = false) String dateEnd) {
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        
        // 教练只能看自己的课程，会员只能看可预约的课程
        if (UserContext.isCoach()) {
            wrapper.eq(Course::getCoachId, UserContext.getCurrentUserId());
        } else if (UserContext.isMember()) {
            // 会员只能查看可预约的课程
            wrapper.eq(Course::getStatus, 1);
        } else if (coachId != null) {
            wrapper.eq(Course::getCoachId, coachId);
        }
        
        if (status != null) {
            wrapper.eq(Course::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Course::getName, keyword);
        }
        if (StringUtils.hasText(dateStart)) {
            wrapper.ge(Course::getDate, java.time.LocalDate.parse(dateStart));
        }
        if (StringUtils.hasText(dateEnd)) {
            wrapper.le(Course::getDate, java.time.LocalDate.parse(dateEnd));
        }
        wrapper.orderByDesc(Course::getCreateTime);
        Page<Course> pageResult = courseService.page(new Page<>(page, size), wrapper);
        return Result.success(PageResult.of(pageResult.getRecords(), pageResult.getTotal()));
    }

    /**
     * 获取单个课程详情 - 所有登录用户可访问
     */
    @GetMapping("/{id}")
    @RequireRole({3, 1, 2})
    public Result<Course> getById(@PathVariable Long id) {
        Course course = courseService.getById(id);
        return Result.success(course);
    }

    /**
     * 获取教练的课程列表 - 教练只能看自己的
     */
    @GetMapping("/coach/{coachId}")
    @RequireRole({3, 2})
    public Result<?> getByCoachId(
            @PathVariable Long coachId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String dateStart,
            @RequestParam(required = false) String dateEnd) {
        if (UserContext.isCoach() && !coachId.equals(UserContext.getCurrentUserId())) {
            return Result.error(403, "无权查看其他教练的课程");
        }
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Course> wrapper =
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Course>()
                .eq(Course::getCoachId, coachId)
                .like(org.springframework.util.StringUtils.hasText(keyword), Course::getName, keyword)
                .ge(org.springframework.util.StringUtils.hasText(dateStart), Course::getDate, dateStart)
                .le(org.springframework.util.StringUtils.hasText(dateEnd), Course::getDate, dateEnd)
                .orderByDesc(Course::getDate);
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Course> pageResult =
            courseService.page(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size), wrapper);
        return Result.success(PageResult.of(pageResult.getRecords(), pageResult.getTotal()));
    }

    /**
     * 新增课程 - 管理员和教练可访问
     */
    @PostMapping
    @RequireRole({3, 2})
    public Result<Void> add(@RequestBody Course course) {
        // 教练只能创建自己的课程
        if (UserContext.isCoach()) {
            course.setCoachId(UserContext.getCurrentUserId());
        }
        
        User coach = userService.getById(course.getCoachId());
        if (coach == null || coach.getRole() != 2) {
            return Result.error(400, "教练不存在");
        }
        course.setCoachName(coach.getRealName());
        course.setEnrolled(0);
        course.setStatus(1);
        if (courseService.checkConflict(course)) {
            return Result.error(400, "时间或场地存在冲突");
        }
        courseService.save(course);
        return Result.success(null, "课程添加成功");
    }

    /**
     * 更新课程 - 管理员可更新所有，教练只能更新自己的
     */
    @PutMapping("/{id}")
    @RequireRole({3, 2})
    public Result<Void> update(@PathVariable Long id, @RequestBody Course course) {
        Course existing = courseService.getById(id);
        if (existing == null) {
            return Result.error(404, "课程不存在");
        }
        
        // 教练只能更新自己的课程
        if (UserContext.isCoach() && !existing.getCoachId().equals(UserContext.getCurrentUserId())) {
            return Result.error(403, "无权更新其他教练的课程");
        }
        
        course.setId(id);
        User coach = userService.getById(course.getCoachId());
        if (coach != null) {
            course.setCoachName(coach.getRealName());
        }
        if (courseService.checkConflict(course)) {
            return Result.error(400, "时间或场地存在冲突");
        }
        
        // 时间或场地变更时通知已预约会员
        if (course.getTime() != null && !course.getTime().equals(existing.getTime())) {
            notificationService.sendCourseChangeNotification(id, "time", course.getTime());
        }
        if (course.getPlace() != null && !course.getPlace().equals(existing.getPlace())) {
            notificationService.sendCourseChangeNotification(id, "place", course.getPlace());
        }
        
        courseService.updateById(course);
        return Result.success(null, "课程更新成功");
    }

    /**
     * 删除课程 - 管理员可删除，教练只能删除自己的
     */
    @DeleteMapping("/{id}")
    @RequireRole({3, 2})
    public Result<Void> delete(@PathVariable Long id) {
        Course existing = courseService.getById(id);
        if (existing == null) {
            return Result.error(404, "课程不存在");
        }
        
        // 教练只能删除自己的课程
        if (UserContext.isCoach() && !existing.getCoachId().equals(UserContext.getCurrentUserId())) {
            return Result.error(403, "无权删除其他教练的课程");
        }
        
        // 检查是否有会员预约
        long bookingCount = memberCourseService.count(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.gym.entity.MemberCourse>()
                .eq(com.gym.entity.MemberCourse::getCourseId, id)
                .ne(com.gym.entity.MemberCourse::getStatus, 3)
        );
        if (bookingCount > 0) {
            return Result.error(400, "该课程已有" + bookingCount + "人预约，请先取消预约后再删除");
        }
        
        // 删除前通知（防万一有预约记录被遗漏）
        notificationService.sendCourseChangeNotification(id, "delete", null);
        
        courseService.removeById(id);
        return Result.success(null, "课程删除成功");
    }

    /**
     * 检查课程冲突 - 所有登录用户可访问
     */
    @PostMapping("/check-conflict")
    @RequireRole({3, 1, 2})
    public Result<Map<String, Object>> checkConflict(@RequestBody Course course) {
        List<Map<String, Object>> conflicts = courseService.getConflictDetails(course);
        Map<String, Object> data = new HashMap<>();
        data.put("conflicts", conflicts);
        data.put("hasConflict", !conflicts.isEmpty());
        return Result.success(data);
    }
}