package com.gym.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gym.entity.Equipment;
import com.gym.entity.Repair;
import com.gym.entity.User;
import com.gym.mapper.RepairMapper;
import com.gym.service.EquipmentService;
import com.gym.service.RepairService;
import com.gym.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;

@Service
public class RepairServiceImpl extends ServiceImpl<RepairMapper, Repair> implements RepairService {

    @Autowired
    private EquipmentService equipmentService;

    @Autowired
    private UserService userService;

    @Override
    @Transactional
    public boolean submit(Long equipmentId, Long reporterId, String description) {
        Equipment equipment = equipmentService.getById(equipmentId);
        User reporter = userService.getById(reporterId);

        if (equipment == null || reporter == null) {
            return false;
        }

        Repair repair = new Repair();
        repair.setEquipmentId(equipmentId);
        repair.setEquipmentName(equipment.getName());
        repair.setReporterId(reporterId);
        repair.setReporterName(reporter.getRealName());
        repair.setReportDate(LocalDate.now());
        repair.setStatus(0);
        repair.setDescription(description);

        boolean saved = save(repair);
        if (saved) {
            equipment.setStatus(3);
            equipmentService.updateById(equipment);
        }
        return saved;
    }
}
