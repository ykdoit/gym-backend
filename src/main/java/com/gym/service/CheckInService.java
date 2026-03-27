package com.gym.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gym.entity.CheckIn;
import java.util.Map;

public interface CheckInService extends IService<CheckIn> {
    boolean checkIn(Long memberId, Long courseId);
    Long getTodayCount();
}
