package com.gym.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gym.entity.Equipment;
import java.util.List;
import java.util.Map;

public interface EquipmentService extends IService<Equipment> {
    List<Map<String, Object>> getMaintenanceReminders();
}
