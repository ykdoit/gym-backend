package com.gym.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gym.entity.Repair;

public interface RepairService extends IService<Repair> {
    boolean submit(Long equipmentId, Long reporterId, String description);
}
