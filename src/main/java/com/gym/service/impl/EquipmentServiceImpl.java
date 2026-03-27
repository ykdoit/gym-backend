package com.gym.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gym.entity.Equipment;
import com.gym.mapper.EquipmentMapper;
import com.gym.service.EquipmentService;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class EquipmentServiceImpl extends ServiceImpl<EquipmentMapper, Equipment> implements EquipmentService {
    @Override
    public List<Map<String, Object>> getMaintenanceReminders() {
        LocalDate today = LocalDate.now();
        return list().stream()
                .filter(e -> {
                    if (e.getNextMaintenance() == null) return false;
                    long days = ChronoUnit.DAYS.between(today, e.getNextMaintenance());
                    return days >= -7 && days <= 7;
                })
                .map(e -> {
                    long days = ChronoUnit.DAYS.between(today, e.getNextMaintenance());
                    String reminderType;
                    if (days < 0) {
                        reminderType = "已逾期";
                    } else if (days == 0) {
                        reminderType = "今天";
                    } else {
                        reminderType = days + "天后";
                    }
                    return Map.<String, Object>of(
                            "id", e.getId(),
                            "name", e.getName(),
                            "code", e.getCode(),
                            "status", e.getStatus(),
                            "nextMaintenance", e.getNextMaintenance().toString(),
                            "daysUntil", days,
                            "isOverdue", days < 0,
                            "reminderType", reminderType
                    );
                })
                .collect(Collectors.toList());
    }
}
