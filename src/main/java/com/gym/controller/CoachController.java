package com.gym.controller;

import com.gym.common.RequireRole;
import com.gym.common.Result;
import com.gym.entity.Course;
import com.gym.entity.User;
import com.gym.service.CourseService;
import com.gym.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/coaches")
public class CoachController {

    @Autowired
    private UserService userService;

    @Autowired
    private CourseService courseService;

    private final org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder passwordEncoder =
        new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();

    /**
     * 获取教练列表 - 管理员和会员可访问
     */
    @GetMapping
    @RequireRole({3, 1})
    public Result<List<User>> list() {
        List<User> list = userService.list(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                .eq(User::getRole, 2)
                .orderByDesc(User::getCreateTime));
        return Result.success(list);
    }

    /**
     * 分页获取教练列表 - 管理员可访问
     */
    @GetMapping("/page")
    @RequireRole({3})
    public Result<com.gym.common.PageResult<User>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<User> pageResult = 
            userService.page(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size),
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                    .eq(User::getRole, 2)
                    .like(org.springframework.util.StringUtils.hasText(keyword), User::getRealName, keyword)
                    .orderByDesc(User::getCreateTime));
        return Result.success(com.gym.common.PageResult.of(pageResult.getRecords(), pageResult.getTotal()));
    }

    /**
     * 获取单个教练详情 - 管理员和教练可访问
     */
    @GetMapping("/{id}")
    @RequireRole({3, 2})
    public Result<User> getById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user == null || user.getRole() != 2) {
            return Result.error(404, "教练不存在");
        }
        return Result.success(user);
    }

    /**
     * 新增教练 - 仅管理员可访问
     */
    @PostMapping
    @RequireRole({3})
    public Result<Void> add(@RequestBody User user) {
        user.setRole(2);
        user.setStatus(1);
        if (user.getPassword() != null && !user.getPassword().startsWith("$2a$")) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        userService.save(user);
        return Result.success(null, "教练添加成功");
    }

    /**
     * 更新教练信息 - 管理员可更新，教练只能更新自己的基本信息
     */
    @PutMapping("/{id}")
    @RequireRole({3, 2})
    public Result<Void> update(@PathVariable Long id, @RequestBody User user) {
        // 教练只能更新自己的信息
        if (com.gym.common.UserContext.isCoach() && !id.equals(com.gym.common.UserContext.getCurrentUserId())) {
            return Result.error(403, "无权更新其他教练信息");
        }
        
        // 教练更新时，不能修改敏感字段
        user.setId(id);
        user.setRole(2);
        userService.updateById(user);
        return Result.success(null, "教练更新成功");
    }

    /**
     * 删除教练 - 仅管理员可访问
     */
    @DeleteMapping("/{id}")
    @RequireRole({3})
    public Result<Void> delete(@PathVariable Long id) {
        // 检查是否有关联课程
        long courseCount = courseService.count(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Course>()
                .eq(Course::getCoachId, id)
        );
        if (courseCount > 0) {
            return Result.error(400, "该教练有" + courseCount + "门课程安排，请先删除或转移课程后再删除教练");
        }
        userService.removeById(id);
        return Result.success(null, "教练删除成功");
    }
}