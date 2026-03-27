package com.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.PageResult;
import com.gym.common.RequireRole;
import com.gym.common.Result;
import com.gym.common.UserContext;
import com.gym.entity.Equipment;
import com.gym.entity.Rental;
import com.gym.entity.Repair;
import com.gym.service.EquipmentService;
import com.gym.service.RentalService;
import com.gym.service.RepairService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/equipment")
public class EquipmentController {

    @Autowired
    private EquipmentService equipmentService;

    @Autowired
    private RentalService rentalService;

    @Autowired
    private RepairService repairService;

    /**
     * 获取器材列表 - 管理员和会员可访问
     */
    @GetMapping
    @RequireRole({3, 1})
    public Result<PageResult<Equipment>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<Equipment> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Equipment::getName, keyword);
        }
        if (status != null) {
            wrapper.eq(Equipment::getStatus, status);
        }
        wrapper.orderByDesc(Equipment::getCreateTime);
        Page<Equipment> pageResult = equipmentService.page(new Page<>(page, size), wrapper);
        return Result.success(PageResult.of(pageResult.getRecords(), pageResult.getTotal()));
    }

    /**
     * 获取单个器材详情 - 管理员和会员可访问
     */
    @GetMapping("/{id}")
    @RequireRole({3, 1})
    public Result<Equipment> getById(@PathVariable Long id) {
        Equipment equipment = equipmentService.getById(id);
        if (equipment == null) {
            return Result.error(404, "器材不存在");
        }
        return Result.success(equipment);
    }

    /**
     * 新增器材 - 仅管理员可访问
     */
    @PostMapping
    @RequireRole({3})
    public Result<Void> add(@RequestBody Equipment equipment) {
        equipment.setStatus(1);
        equipmentService.save(equipment);
        return Result.success(null, "器材添加成功");
    }

    /**
     * 更新器材 - 仅管理员可访问
     */
    @PutMapping("/{id}")
    @RequireRole({3})
    public Result<Void> update(@PathVariable Long id, @RequestBody Equipment equipment) {
        equipment.setId(id);
        equipmentService.updateById(equipment);
        return Result.success(null, "器材更新成功");
    }

    /**
     * 删除器材 - 仅管理员可访问
     */
    @DeleteMapping("/{id}")
    @RequireRole({3})
    public Result<Void> delete(@PathVariable Long id) {
        // 检查是否有租借记录
        long rentalCount = rentalService.count(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.gym.entity.Rental>()
                .eq(com.gym.entity.Rental::getEquipmentId, id)
                .eq(com.gym.entity.Rental::getStatus, 0)
        );
        if (rentalCount > 0) {
            return Result.error(400, "该器材有" + rentalCount + "条待审批的租借申请，请先处理租借记录后再删除");
        }

        // 检查是否有报修记录
        long repairCount = repairService.count(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.gym.entity.Repair>()
                .eq(com.gym.entity.Repair::getEquipmentId, id)
                .eq(com.gym.entity.Repair::getStatus, 0)
        );
        if (repairCount > 0) {
            return Result.error(400, "该器材有" + repairCount + "条待处理的报修记录，请先处理报修记录后再删除");
        }

        // 检查是否有进行中的租借（已通过未归还）
        long activeRentalCount = rentalService.count(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.gym.entity.Rental>()
                .eq(com.gym.entity.Rental::getEquipmentId, id)
                .eq(com.gym.entity.Rental::getStatus, 1)
        );
        if (activeRentalCount > 0) {
            return Result.error(400, "该器材有" + activeRentalCount + "条进行中的租借，请先处理租借记录后再删除");
        }

        equipmentService.removeById(id);
        return Result.success(null, "器材删除成功");
    }

    /**
     * 记录保养 - 仅管理员可访问
     */
    @PostMapping("/{id}/maintenance")
    @RequireRole({3})
    public Result<Void> recordMaintenance(@PathVariable Long id, @RequestBody Equipment equipment) {
        Equipment existing = equipmentService.getById(id);
        if (existing == null) {
            return Result.error(404, "器材不存在");
        }
        existing.setLastMaintenance(LocalDate.now());
        if (equipment.getNextMaintenance() != null) {
            existing.setNextMaintenance(equipment.getNextMaintenance());
        }
        equipmentService.updateById(existing);
        return Result.success(null, "保养记录已保存");
    }

    /**
     * 获取保养提醒列表 - 仅管理员可访问
     */
    @GetMapping("/maintenance-reminders")
    @RequireRole({3})
    public Result<List<Equipment>> getMaintenanceReminders() {
        LocalDate today = LocalDate.now();
        LocalDate nextWeek = today.plusDays(7);
        List<Equipment> list = equipmentService.list(
            new LambdaQueryWrapper<Equipment>()
                .le(Equipment::getNextMaintenance, nextWeek)
                .ge(Equipment::getNextMaintenance, today)
                .orderByAsc(Equipment::getNextMaintenance)
        );
        return Result.success(list);
    }
}