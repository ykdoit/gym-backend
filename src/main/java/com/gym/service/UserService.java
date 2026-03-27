package com.gym.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gym.entity.User;
import java.util.List;
import java.util.Map;

public interface UserService extends IService<User> {
    User login(String username, String password);
    boolean changePassword(Long userId, String oldPassword, String newPassword);
    List<Map<String, Object>> getMemberTrend();
}
