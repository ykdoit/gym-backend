package com.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gym.entity.Equipment;
import com.gym.entity.Rental;
import com.gym.entity.User;
import com.gym.mapper.RentalMapper;
import com.gym.service.EquipmentService;
import com.gym.service.RentalService;
import com.gym.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class RentalServiceImpl extends ServiceImpl<RentalMapper, Rental> implements RentalService {

    @Autowired
    private UserService userService;

    @Autowired
    private EquipmentService equipmentService;

    @Override
    public List<Rental> getByStatus(Integer status) {
        if (status == null) {
            return list();
        }
        return list(new LambdaQueryWrapper<Rental>().eq(Rental::getStatus, status));
    }

    @Override
    public boolean apply(Long memberId, Long equipmentId, String reason) {
        User member = userService.getById(memberId);
        Equipment equipment = equipmentService.getById(equipmentId);

        if (member == null || equipment == null || equipment.getCanRent() != 1) {
            return false;
        }

        Rental rental = new Rental();
        rental.setMemberId(memberId);
        rental.setMemberName(member.getRealName());
        rental.setEquipmentId(equipmentId);
        rental.setEquipmentName(equipment.getName());
        rental.setApplyDate(LocalDate.now());
        rental.setStatus(0);
        rental.setReason(reason);

        return save(rental);
    }

    @Override
    public boolean approve(Long id, boolean approved) {
        Rental rental = getById(id);
        if (rental == null) {
            return false;
        }
        rental.setStatus(approved ? 1 : 2);
        return updateById(rental);
    }

    @Override
    public boolean returnEquipment(Long id, Long memberId) {
        Rental rental = getById(id);
        if (rental == null) {
            return false;
        }
        // 只有已通过审批的租借才能归还
        if (rental.getStatus() != 1) {
            return false;
        }
        // 验证归还人
        if (memberId != null && !rental.getMemberId().equals(memberId)) {
            return false;
        }
        rental.setStatus(3); // 已归还
        rental.setReturnDate(LocalDate.now());
        return updateById(rental);
    }
}
