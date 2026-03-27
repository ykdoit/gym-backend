package com.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.PageResult;
import com.gym.common.RequireRole;
import com.gym.common.Result;
import com.gym.common.UserContext;
import com.gym.entity.MemberCourse;
import com.gym.service.MemberCourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/member-courses")
public class MemberCourseController {

    @Autowired
    private MemberCourseService memberCourseService;

    @Autowired
    private com.gym.service.CourseService courseService;

    /**
     * 获取预约记录列表 - 管理员可看全部，教练可看自己课程的预约，会员可看自己的
     */
    @GetMapping
    @RequireRole({3, 1, 2})
    public Result<PageResult<MemberCourse>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String courseName) {
        LambdaQueryWrapper<MemberCourse> wrapper = new LambdaQueryWrapper<>();

        // 会员只能查看自己的预约
        if (UserContext.isMember()) {
            wrapper.eq(MemberCourse::getMemberId, UserContext.getCurrentUserId());
        } else if (memberId != null) {
            wrapper.eq(MemberCourse::getMemberId, memberId);
        }

        if (courseId != null) {
            wrapper.eq(MemberCourse::getCourseId, courseId);
        }
        if (status != null) {
            wrapper.eq(MemberCourse::getStatus, status);
        }
        if (courseName != null && !courseName.isEmpty()) {
            wrapper.like(MemberCourse::getCourseName, courseName);
        }
        wrapper.orderByDesc(MemberCourse::getCreateTime);
        Page<MemberCourse> pageResult = memberCourseService.page(new Page<>(page, size), wrapper);
        pageResult.getRecords().forEach(mc -> {
            com.gym.entity.Course course = courseService.getById(mc.getCourseId());
            if (course != null) {
                mc.setCoachId(course.getCoachId());
                mc.setCoachName(course.getCoachName());
            }
        });
        return Result.success(PageResult.of(pageResult.getRecords(), pageResult.getTotal()));
    }

    /**
     * 获取会员的预约课程列表 - 会员只能查看自己的
     */
    @GetMapping("/member/{memberId}")
    @RequireRole({3, 1, 2})
    public Result<List<MemberCourse>> getByMemberId(@PathVariable Long memberId) {
        // 会员只能查看自己的预约
        if (UserContext.isMember() && !memberId.equals(UserContext.getCurrentUserId())) {
            return Result.error(403, "无权查看他人预约记录");
        }
        List<MemberCourse> list = memberCourseService.getByMemberId(memberId);
        return Result.success(list);
    }

    /**
     * 获取课程的预约学员列表 - 管理员和教练可访问
     */
    @GetMapping("/course/{courseId}")
    @RequireRole({3, 2})
    public Result<List<MemberCourse>> getByCourseId(@PathVariable Long courseId) {
        List<MemberCourse> list = memberCourseService.getByCourseId(courseId);
        return Result.success(list);
    }

    /**
     * 预约课程 - 会员可访问
     */
    @PostMapping("/enroll")
    @RequireRole({3, 1})
    public Result<Void> enroll(@RequestBody Map<String, Long> params) {
        Long memberId = params.get("memberId");
        Long courseId = params.get("courseId");
        
        // 会员只能预约自己的
        if (UserContext.isMember() && !memberId.equals(UserContext.getCurrentUserId())) {
            return Result.error(403, "无权代他人预约");
        }
        
        try {
            boolean success = memberCourseService.enroll(memberId, courseId);
            if (!success) {
                return Result.error(400, "预约失败");
            }
            return Result.success(null, "预约成功");
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    /**
     * 取消预约 - 会员只能取消自己的预约
     */
    @PostMapping("/cancel/{id}")
    @RequireRole({3, 1})
    public Result<Void> cancel(@PathVariable Long id) {
        MemberCourse record = memberCourseService.getById(id);
        if (record == null) {
            return Result.error(404, "记录不存在");
        }
        
        // 会员只能取消自己的预约
        if (UserContext.isMember() && !record.getMemberId().equals(UserContext.getCurrentUserId())) {
            return Result.error(403, "无权取消他人预约");
        }
        
        try {
            boolean success = memberCourseService.cancel(id);
            if (!success) {
                return Result.error(404, "记录不存在或已取消");
            }
            return Result.success(null, "取消成功");
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    /**
     * 签到 - 会员只能签自己的到
     */
    @PostMapping("/check-in/{id}")
    @RequireRole({3, 1})
    public Result<Void> checkIn(@PathVariable Long id) {
        MemberCourse record = memberCourseService.getById(id);
        if (record == null) {
            return Result.error(404, "记录不存在");
        }
        
        // 会员只能签自己的到
        if (UserContext.isMember() && !record.getMemberId().equals(UserContext.getCurrentUserId())) {
            return Result.error(403, "无权代他人签到");
        }
        
        boolean success = memberCourseService.checkInCourse(id);
        if (!success) {
            return Result.error(404, "记录不存在");
        }
        return Result.success(null, "签到成功");
    }
}