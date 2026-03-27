package com.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.PageResult;
import com.gym.common.RequireRole;
import com.gym.common.Result;
import com.gym.common.UserContext;
import com.gym.entity.Rental;
import com.gym.service.RentalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/rentals")
public class RentalController {

    @Autowired
    private RentalService rentalService;

    /**
     * 获取器材租借列表 - 管理员可看全部，会员只能看自己的
     */
    @GetMapping
    @RequireRole({3, 1})
    public Result<PageResult<Rental>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<Rental> wrapper = new LambdaQueryWrapper<>();
        
        // 会员只能查看自己的租借记录
        if (UserContext.isMember()) {
            wrapper.eq(Rental::getMemberId, UserContext.getCurrentUserId());
        } else if (memberId != null) {
            wrapper.eq(Rental::getMemberId, memberId);
        }
        
        if (status != null) {
            wrapper.eq(Rental::getStatus, status);
        }
        wrapper.orderByDesc(Rental::getCreateTime);
        Page<Rental> pageResult = rentalService.page(new Page<>(page, size), wrapper);
        return Result.success(PageResult.of(pageResult.getRecords(), pageResult.getTotal()));
    }

    /**
     * 申请租借 - 会员可访问
     */
    @PostMapping("/apply")
    @RequireRole({3, 1})
    public Result<Void> apply(@RequestBody Map<String, Object> params) {
        Long memberId = Long.valueOf(params.get("memberId").toString());
        Long equipmentId = Long.valueOf(params.get("equipmentId").toString());
        String reason = params.get("reason") != null ? params.get("reason").toString() : null;
        
        // 会员只能申请自己的
        if (UserContext.isMember() && !memberId.equals(UserContext.getCurrentUserId())) {
            return Result.error(403, "无权代他人申请");
        }
        
        boolean success = rentalService.apply(memberId, equipmentId, reason);
        if (!success) {
            return Result.error(400, "租借申请失败，请检查器材是否可租借");
        }
        return Result.success(null, "租借申请已提交");
    }

    /**
     * 审批租借 - 仅管理员可访问
     */
    @PostMapping("/approve/{id}")
    @RequireRole({3})
    public Result<Void> approve(@PathVariable Long id, @RequestBody Map<String, Boolean> params) {
        Boolean approved = params.get("approved");
        Rental rental = rentalService.getById(id);
        if (rental == null) {
            return Result.error(404, "租借记录不存在");
        }
        rental.setStatus(approved ? 1 : 2); // 1=通过, 2=拒绝
        rentalService.updateById(rental);
        return Result.success(null, approved ? "已通过" : "已拒绝");
    }

    /**
     * 归还器材 - 会员只能归还自己的，管理员可操作所有
     */
    @PostMapping("/return/{id}")
    @RequireRole({3, 1})
    public Result<Void> returnEquipment(@PathVariable Long id) {
        Rental rental = rentalService.getById(id);
        if (rental == null) {
            return Result.error(404, "租借记录不存在");
        }
        
        // 会员只能归还自己的
        if (UserContext.isMember() && !rental.getMemberId().equals(UserContext.getCurrentUserId())) {
            return Result.error(403, "无权操作他人租借记录");
        }
        
        // 只有已通过的租借才能归还
        if (rental.getStatus() != 1) {
            return Result.error(400, "该租借未通过审批或已归还");
        }
        
        boolean success = rentalService.returnEquipment(id, UserContext.getCurrentUserId());
        if (!success) {
            return Result.error(400, "归还失败");
        }
        return Result.success(null, "归还成功");
    }
}