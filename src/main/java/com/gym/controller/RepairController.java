package com.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.PageResult;
import com.gym.common.RequireRole;
import com.gym.common.Result;
import com.gym.common.UserContext;
import com.gym.entity.Repair;
import com.gym.service.RepairService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/repairs")
public class RepairController {

    @Autowired
    private RepairService repairService;

    /**
     * 获取报修列表 - 管理员可看全部，用户只能看自己的
     */
    @GetMapping
    @RequireRole({3, 1, 2})
    public Result<PageResult<Repair>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long reporterId,
            @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<Repair> wrapper = new LambdaQueryWrapper<>();
        
        // 普通用户只能查看自己的报修记录
        if (UserContext.isMember() || UserContext.isCoach()) {
            wrapper.eq(Repair::getReporterId, UserContext.getCurrentUserId());
        } else if (reporterId != null) {
            wrapper.eq(Repair::getReporterId, reporterId);
        }
        
        if (status != null) {
            wrapper.eq(Repair::getStatus, status);
        }
        wrapper.orderByDesc(Repair::getCreateTime);
        Page<Repair> pageResult = repairService.page(new Page<>(page, size), wrapper);
        return Result.success(PageResult.of(pageResult.getRecords(), pageResult.getTotal()));
    }

    /**
     * 提交报修 - 所有登录用户可访问
     */
    @PostMapping("/submit")
    @RequireRole({3, 1, 2})
    public Result<Void> submit(@RequestBody Map<String, Object> params) {
        Long equipmentId = Long.valueOf(params.get("equipmentId").toString());
        String description = params.get("description") != null ? params.get("description").toString() : "";
        
        boolean success = repairService.submit(equipmentId, UserContext.getCurrentUserId(), description);
        if (!success) {
            return Result.error(400, "报修提交失败，请检查器材是否存在");
        }
        return Result.success(null, "报修提交成功");
    }

    /**
     * 更新报修状态 - 仅管理员可访问
     */
    @PutMapping("/{id}")
    @RequireRole({3})
    public Result<Void> update(@PathVariable Long id, @RequestBody Repair repair) {
        repair.setId(id);
        repairService.updateById(repair);
        return Result.success(null, "报修状态已更新");
    }
}