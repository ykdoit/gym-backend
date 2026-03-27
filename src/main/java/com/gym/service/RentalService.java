package com.gym.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gym.entity.Rental;
import java.util.List;

public interface RentalService extends IService<Rental> {
    List<Rental> getByStatus(Integer status);
    boolean apply(Long memberId, Long equipmentId, String reason);
    boolean approve(Long id, boolean approved);
    boolean returnEquipment(Long id, Long memberId);
}
