package com.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.PageResult;
import com.gym.common.RequireRole;
import com.gym.common.Result;
import com.gym.common.UserContext;
import com.gym.entity.User;
import com.gym.service.MemberCourseService;
import com.gym.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    @Autowired
    private UserService userService;

    @Autowired
    private MemberCourseService memberCourseService;

    private final org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder passwordEncoder =
        new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();

    /**
     * 获取会员列表 - 管理员和教练可访问
     */
    @GetMapping
    @RequireRole({3, 2})
    public Result<PageResult<Map<String, Object>>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String expireStart,
            @RequestParam(required = false) String expireEnd) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .eq(User::getRole, 1);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(User::getRealName, keyword)
                    .or().like(User::getPhone, keyword)
                    .or().like(User::getMemberCard, keyword));
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        if (StringUtils.hasText(expireStart)) {
            wrapper.ge(User::getExpireDate, java.time.LocalDate.parse(expireStart));
        }
        if (StringUtils.hasText(expireEnd)) {
            wrapper.le(User::getExpireDate, java.time.LocalDate.parse(expireEnd));
        }
        wrapper.orderByDesc(User::getCreateTime);
        Page<User> pageResult = userService.page(new Page<>(page, size), wrapper);

        List<Map<String, Object>> list = pageResult.getRecords().stream().map(user -> {
            Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", user.getId());
            map.put("username", user.getUsername());
            map.put("realName", user.getRealName());
            map.put("phone", user.getPhone());
            map.put("role", user.getRole());
            map.put("avatar", user.getAvatar());
            map.put("status", user.getStatus());
            map.put("memberCard", user.getMemberCard());
            map.put("expireDate", user.getExpireDate());
            map.put("courseCount", user.getCourseCount());
            return map;
        }).collect(Collectors.toList());

        return Result.success(PageResult.of(list, pageResult.getTotal()));
    }

    /**
     * 获取单个会员详情 - 管理员、教练可访问，会员只能查看自己
     */
    @GetMapping("/{id}")
    @RequireRole({3, 2})
    public Result<Map<String, Object>> getById(@PathVariable Long id) {
        // 会员只能查看自己的信息
        if (UserContext.isMember() && !id.equals(UserContext.getCurrentUserId())) {
            return Result.error(403, "无权查看其他会员信息");
        }
        
        User user = userService.getById(id);
        if (user == null || user.getRole() != 1) {
            return Result.error(404, "会员不存在");
        }
        Map<String, Object> map = new java.util.HashMap<>();
        map.put("id", user.getId());
        map.put("username", user.getUsername());
        map.put("realName", user.getRealName());
        map.put("phone", user.getPhone());
        map.put("role", user.getRole());
        map.put("avatar", user.getAvatar());
        map.put("status", user.getStatus());
        map.put("memberCard", user.getMemberCard());
        map.put("expireDate", user.getExpireDate());
        map.put("courseCount", user.getCourseCount());
        return Result.success(map);
    }

    /**
     * 新增会员 - 仅管理员可访问
     */
    @PostMapping
    @RequireRole({3})
    public Result<Void> add(@RequestBody User user) {
        user.setRole(1);
        user.setStatus(1);
        user.setCourseCount(0);
        
        // 自动生成会员卡号：M + 10位数字
        if (user.getMemberCard() == null || user.getMemberCard().isEmpty()) {
            String cardNumber = "M" + System.currentTimeMillis() % 10000000000L;
            user.setMemberCard(cardNumber);
        }
        
        if (user.getPassword() != null && !user.getPassword().startsWith("$2a$")) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        userService.save(user);
        return Result.success(null, "会员添加成功");
    }

    /**
     * 更新会员信息 - 管理员可更新，会员只能更新自己的基本信息
     */
    @PutMapping("/{id}")
    @RequireRole({3, 1})
    public Result<Void> update(@PathVariable Long id, @RequestBody User user) {
        // 会员只能更新自己的信息，且不能修改敏感字段
        if (UserContext.isMember()) {
            if (!id.equals(UserContext.getCurrentUserId())) {
                return Result.error(403, "无权更新其他会员信息");
            }
            // 会员更新时，只能更新部分字段
            user.setRole(null);
            user.setStatus(null);
            user.setCourseCount(null);
        }
        user.setId(id);
        user.setRole(1);
        userService.updateById(user);
        return Result.success(null, "会员更新成功");
    }

    /**
     * 删除会员 - 仅管理员可访问
     */
    @DeleteMapping("/{id}")
    @RequireRole({3})
    public Result<Void> delete(@PathVariable Long id) {
        // 检查是否有未取消的课程预约
        long bookingCount = memberCourseService.count(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.gym.entity.MemberCourse>()
                .eq(com.gym.entity.MemberCourse::getMemberId, id)
                .ne(com.gym.entity.MemberCourse::getStatus, 3)
        );
        if (bookingCount > 0) {
            return Result.error(400, "该会员有未取消的课程预约，请先取消预约后再删除");
        }
        userService.removeById(id);
        return Result.success(null, "会员删除成功");
    }

    /**
     * 修改密码 - 会员只能修改自己的密码，管理员可以重置
     */
    @PutMapping("/{id}/password")
    @RequireRole({3, 1})
    public Result<Void> changePassword(@PathVariable Long id, @RequestBody Map<String, String> params) {
        // 会员只能修改自己的密码
        if (UserContext.isMember() && !id.equals(UserContext.getCurrentUserId())) {
            return Result.error(403, "无权修改他人密码");
        }
        
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        if (oldPassword == null || newPassword == null) {
            return Result.error(400, "参数不完整");
        }
        boolean success = userService.changePassword(id, oldPassword, newPassword);
        if (!success) {
            return Result.error(400, "原密码错误");
        }
        return Result.success(null, "密码修改成功");
    }

    /**
     * 更新头像 - 会员只能更新自己的头像
     */
    @PutMapping("/{id}/avatar")
    @RequireRole({3, 1})
    public Result<Void> updateAvatar(@PathVariable Long id, @RequestBody Map<String, String> params) {
        // 会员只能更新自己的头像
        if (UserContext.isMember() && !id.equals(UserContext.getCurrentUserId())) {
            return Result.error(403, "无权更新他人头像");
        }
        
        String avatar = params.get("avatar");
        if (avatar == null || avatar.trim().isEmpty()) {
            return Result.error(400, "头像地址不能为空");
        }

        User user = userService.getById(id);
        if (user == null || user.getRole() != 1) {
            return Result.error(404, "会员不存在");
        }

        User updateUser = new User();
        updateUser.setId(id);
        updateUser.setAvatar(avatar);
        userService.updateById(updateUser);

        return Result.success(null, "头像更新成功");
    }
}