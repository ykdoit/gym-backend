-- 健身房管理系统数据库
CREATE DATABASE IF NOT EXISTS gym_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gym_management;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL COMMENT '密码',
  `real_name` varchar(50) NOT NULL COMMENT '真实姓名',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `role` tinyint NOT NULL DEFAULT 1 COMMENT '角色: 1-会员 2-教练 3-管理员',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像URL',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
  `specialty` varchar(255) DEFAULT NULL COMMENT '专长(教练)',
  `intro` text COMMENT '简介(教练)',
  `member_card` varchar(50) DEFAULT NULL COMMENT '会员卡号(会员)',
  `expire_date` date DEFAULT NULL COMMENT '到期日期(会员)',
  `course_count` int DEFAULT 0 COMMENT '剩余课程数(会员)',
  `deleted` int NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-正常 1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 课程表
CREATE TABLE IF NOT EXISTS `course` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(100) NOT NULL COMMENT '课程名称',
  `coach_id` bigint NOT NULL COMMENT '教练ID',
  `coach_name` varchar(50) DEFAULT NULL COMMENT '教练姓名(冗余)',
  `date` date NOT NULL COMMENT '上课日期',
  `time` varchar(50) NOT NULL COMMENT '上课时间段',
  `place` varchar(100) NOT NULL COMMENT '上课地点',
  `capacity` int NOT NULL DEFAULT 20 COMMENT '容量',
  `enrolled` int NOT NULL DEFAULT 0 COMMENT '已预约人数',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态: 0-已取消 1-正常 2-已结束',
  `intro` text COMMENT '课程简介',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-正常 1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_coach_id` (`coach_id`),
  KEY `idx_date` (`date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';

-- 会员课程预约记录表
CREATE TABLE IF NOT EXISTS `member_course` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `member_id` bigint NOT NULL COMMENT '会员ID',
  `member_name` varchar(50) DEFAULT NULL COMMENT '会员姓名(冗余)',
  `course_id` bigint NOT NULL COMMENT '课程ID',
  `course_name` varchar(100) DEFAULT NULL COMMENT '课程名称(冗余)',
  `date` date DEFAULT NULL COMMENT '上课日期(冗余)',
  `time` varchar(50) DEFAULT NULL COMMENT '上课时间(冗余)',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态: 1-已预约 2-已完成 3-已取消',
  `check_in` tinyint NOT NULL DEFAULT 0 COMMENT '是否签到: 0-未签到 1-已签到',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-正常 1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_member_id` (`member_id`),
  KEY `idx_course_id` (`course_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员课程预约记录表';

-- 器材表
CREATE TABLE IF NOT EXISTS `equipment` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(100) NOT NULL COMMENT '器材名称',
  `code` varchar(50) NOT NULL COMMENT '器材编号',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态: 1-正常 2-待保养 3-待维修',
  `last_maintenance` date DEFAULT NULL COMMENT '上次保养日期',
  `next_maintenance` date DEFAULT NULL COMMENT '下次保养日期',
  `can_rent` tinyint NOT NULL DEFAULT 1 COMMENT '是否可租借: 0-否 1-是',
  `deleted` int NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-正常 1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='器材表';

-- 租借记录表
CREATE TABLE IF NOT EXISTS `rental` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `member_id` bigint NOT NULL COMMENT '会员ID',
  `member_name` varchar(50) DEFAULT NULL COMMENT '会员姓名(冗余)',
  `equipment_id` bigint NOT NULL COMMENT '器材ID',
  `equipment_name` varchar(100) DEFAULT NULL COMMENT '器材名称(冗余)',
  `apply_date` date NOT NULL COMMENT '申请日期',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态: 0-待审批 1-已通过 2-已拒绝',
  `reason` varchar(500) DEFAULT NULL COMMENT '申请原因',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_member_id` (`member_id`),
  KEY `idx_equipment_id` (`equipment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='租借记录表';

-- 报修记录表
CREATE TABLE IF NOT EXISTS `repair` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `equipment_id` bigint NOT NULL COMMENT '器材ID',
  `equipment_name` varchar(100) DEFAULT NULL COMMENT '器材名称(冗余)',
  `reporter_id` bigint NOT NULL COMMENT '报修人ID',
  `reporter_name` varchar(50) DEFAULT NULL COMMENT '报修人姓名(冗余)',
  `report_date` date NOT NULL COMMENT '报修日期',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态: 0-待处理 1-维修中 2-已完成',
  `description` varchar(500) DEFAULT NULL COMMENT '问题描述',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_equipment_id` (`equipment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报修记录表';

-- 教学评价表
CREATE TABLE IF NOT EXISTS `evaluation` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `course_id` bigint NOT NULL COMMENT '课程ID',
  `course_name` varchar(100) DEFAULT NULL COMMENT '课程名称(冗余)',
  `member_id` bigint NOT NULL COMMENT '会员ID',
  `member_name` varchar(50) DEFAULT NULL COMMENT '会员姓名(冗余)',
  `coach_id` bigint NOT NULL COMMENT '教练ID',
  `coach_name` varchar(50) DEFAULT NULL COMMENT '教练姓名(冗余)',
  `date` date NOT NULL COMMENT '评价日期',
  `content` text COMMENT '评价内容',
  `score` int DEFAULT 5 COMMENT '评分(1-5)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_course_id` (`course_id`),
  KEY `idx_coach_id` (`coach_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教学评价表';

-- 签到记录表
CREATE TABLE IF NOT EXISTS `check_in` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `member_id` bigint NOT NULL COMMENT '会员ID',
  `member_name` varchar(50) DEFAULT NULL COMMENT '会员姓名(冗余)',
  `check_in_time` datetime NOT NULL COMMENT '签到时间',
  `type` tinyint NOT NULL DEFAULT 1 COMMENT '签到类型: 1-入场 2-课程签到',
  `course_id` bigint DEFAULT NULL COMMENT '课程ID(课程签到时)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_member_id` (`member_id`),
  KEY `idx_check_in_time` (`check_in_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='签到记录表';

-- 插入初始用户数据
INSERT INTO `user` (`id`, `username`, `password`, `real_name`, `phone`, `role`, `status`, `specialty`, `intro`, `member_card`, `expire_date`, `course_count`, `create_time`) VALUES
(1, 'admin', '$2a$10$lYAMditSGHAs86Yojc0.KetgZlM5aDxTI5yeSNQHj0PEz86UvKcna', '管理员', '13800138000', 3, 1, NULL, NULL, NULL, NULL, 0, '2025-10-01 00:00:00'),
(2, 'coach01', '$2a$10$lYAMditSGHAs86Yojc0.KetgZlM5aDxTI5yeSNQHj0PEz86UvKcna', '李教练', '13800138001', 2, 1, '瑜伽、普拉提', '10年瑜伽教学经验，擅长减脂塑形', NULL, NULL, 0, '2025-10-01 00:00:00'),
(3, 'coach02', '$2a$10$lYAMditSGHAs86Yojc0.KetgZlM5aDxTI5yeSNQHj0PEz86UvKcna', '王教练', '13800138002', 2, 1, '动感单车、拳击', '8年健身教学经验，体能训练专家', NULL, NULL, 0, '2025-10-01 00:00:00'),
(4, 'member01', '$2a$10$lYAMditSGHAs86Yojc0.KetgZlM5aDxTI5yeSNQHj0PEz86UvKcna', '谢佳霖', '13800138003', 1, 1, NULL, NULL, 'VIP001', '2026-12-31', 20, '2025-11-15 10:00:00'),
(5, 'member02', '$2a$10$lYAMditSGHAs86Yojc0.KetgZlM5aDxTI5yeSNQHj0PEz86UvKcna', '张三', '13800138004', 1, 1, NULL, NULL, 'VIP002', '2026-06-30', 15, '2025-11-20 14:00:00'),
-- 添加更多会员数据以展示增长趋势
(6, 'member03', '$2a$10$lYAMditSGHAs86Yojc0.KetgZlM5aDxTI5yeSNQHj0PEz86UvKcna', '李明', '13800138005', 1, 1, NULL, NULL, 'VIP003', '2026-08-15', 25, '2025-12-01 09:00:00'),
(7, 'member04', '$2a$10$lYAMditSGHAs86Yojc0.KetgZlM5aDxTI5yeSNQHj0PEz86UvKcna', '王芳', '13800138006', 1, 1, NULL, NULL, 'VIP004', '2026-09-20', 30, '2025-12-05 11:00:00'),
(8, 'member05', '$2a$10$lYAMditSGHAs86Yojc0.KetgZlM5aDxTI5yeSNQHj0PEz86UvKcna', '赵强', '13800138007', 1, 1, NULL, NULL, 'VIP005', '2026-10-10', 18, '2025-12-10 16:00:00'),
(9, 'member06', '$2a$10$lYAMditSGHAs86Yojc0.KetgZlM5aDxTI5yeSNQHj0PEz86UvKcna', '刘洋', '13800138008', 1, 1, NULL, NULL, 'VIP006', '2026-11-30', 22, '2026-01-02 10:00:00'),
(10, 'member07', '$2a$10$lYAMditSGHAs86Yojc0.KetgZlM5aDxTI5yeSNQHj0PEz86UvKcna', '陈静', '13800138009', 1, 1, NULL, NULL, 'VIP007', '2026-12-25', 28, '2026-01-08 14:30:00'),
(11, 'member08', '$2a$10$lYAMditSGHAs86Yojc0.KetgZlM5aDxTI5yeSNQHj0PEz86UvKcna', '周杰', '13800138010', 1, 1, NULL, NULL, 'VIP008', '2027-01-15', 20, '2026-01-15 09:00:00'),
(12, 'member09', '$2a$10$lYAMditSGHAs86Yojc0.KetgZlM5aDxTI5yeSNQHj0PEz86UvKcna', '吴敏', '13800138011', 1, 1, NULL, NULL, 'VIP009', '2027-02-20', 15, '2026-02-01 11:00:00'),
(13, 'member10', '$2a$10$lYAMditSGHAs86Yojc0.KetgZlM5aDxTI5yeSNQHj0PEz86UvKcna', '郑华', '13800138012', 1, 1, NULL, NULL, 'VIP010', '2027-03-10', 30, '2026-02-10 15:00:00'),
(14, 'member11', '$2a$10$lYAMditSGHAs86Yojc0.KetgZlM5aDxTI5yeSNQHj0PEz86UvKcna', '孙丽', '13800138013', 1, 1, NULL, NULL, 'VIP011', '2027-04-05', 25, '2026-02-20 10:00:00'),
(15, 'member12', '$2a$10$lYAMditSGHAs86Yojc0.KetgZlM5aDxTI5yeSNQHj0PEz86UvKcna', '黄伟', '13800138014', 1, 1, NULL, NULL, 'VIP012', '2027-05-01', 20, '2026-03-01 08:00:00'),
(16, 'member13', '$2a$10$lYAMditSGHAs86Yojc0.KetgZlM5aDxTI5yeSNQHj0PEz86UvKcna', '许娜', '13800138015', 1, 1, NULL, NULL, 'VIP013', '2027-05-20', 18, '2026-03-05 13:00:00'),
(17, 'member14', '$2a$10$lYAMditSGHAs86Yojc0.KetgZlM5aDxTI5yeSNQHj0PEz86UvKcna', '朱峰', '13800138016', 1, 1, NULL, NULL, 'VIP014', '2027-06-15', 22, '2026-03-10 16:00:00'),
(18, 'member15', '$2a$10$lYAMditSGHAs86Yojc0.KetgZlM5aDxTI5yeSNQHj0PEz86UvKcna', '罗琳', '13800138017', 1, 1, NULL, NULL, 'VIP015', '2027-07-01', 30, '2026-03-15 11:00:00'),
(19, 'member16', '$2a$10$lYAMditSGHAs86Yojc0.KetgZlM5aDxTI5yeSNQHj0PEz86UvKcna', '梁涛', '13800138018', 1, 1, NULL, NULL, 'VIP016', '2027-08-01', 25, '2026-03-18 09:00:00'),
(20, 'member17', '$2a$10$lYAMditSGHAs86Yojc0.KetgZlM5aDxTI5yeSNQHj0PEz86UvKcna', '宋雪', '13800138019', 1, 1, NULL, NULL, 'VIP017', '2027-08-20', 20, '2026-03-20 14:00:00'),
(21, 'member18', '$2a$10$lYAMditSGHAs86Yojc0.KetgZlM5aDxTI5yeSNQHj0PEz86UvKcna', '谢晋', '13800138020', 1, 1, NULL, NULL, 'VIP018', '2027-09-10', 15, '2026-03-22 10:00:00'),
(22, 'member19', '$2a$10$lYAMditSGHAs86Yojc0.KetgZlM5aDxTI5yeSNQHj0PEz86UvKcna', '唐欣', '13800138021', 1, 1, NULL, NULL, 'VIP019', '2027-10-01', 28, '2026-03-24 12:00:00'),
(23, 'member20', '$2a$10$lYAMditSGHAs86Yojc0.KetgZlM5aDxTI5yeSNQHj0PEz86UvKcna', '韩冰', '13800138022', 1, 1, NULL, NULL, 'VIP020', '2027-11-01', 30, '2026-03-25 08:00:00');


-- 插入课程数据
INSERT INTO `course` (`id`, `name`, `coach_id`, `coach_name`, `date`, `time`, `place`, `capacity`, `enrolled`, `status`, `intro`) VALUES
(1, '瑜伽课', 2, '李教练', '2026-03-23', '18:00-19:00', '1号教室', 20, 8, 1, '适合初学者的瑜伽入门课程，注重呼吸调节和基础体式'),
(2, '动感单车', 3, '王教练', '2026-03-23', '19:00-20:00', '单车房', 20, 15, 1, '高强度的有氧训练，快速燃烧脂肪'),
(3, '普拉提', 2, '李教练', '2026-03-24', '10:00-11:00', '2号教室', 15, 5, 1, '核心力量训练，改善体态'),
(4, '拳击训练', 3, '王教练', '2026-03-24', '14:00-15:00', '拳击室', 10, 6, 1, '释放压力，提升心肺功能');

-- 插入器材数据
INSERT INTO `equipment` (`id`, `name`, `code`, `status`, `last_maintenance`, `next_maintenance`, `can_rent`) VALUES
(1, '跑步机', 'EQ001', 1, '2026-03-01', '2026-04-01', 1),
(2, '哑铃套装', 'EQ002', 1, '2026-02-15', '2026-05-15', 1),
(3, '动感单车', 'EQ003', 2, '2026-01-20', '2026-03-20', 0),
(4, '瑜伽垫', 'EQ004', 1, '2026-03-10', '2026-06-10', 1),
(5, '卧推架', 'EQ005', 3, '2026-02-01', '2026-05-01', 0);

-- 插入会员课程预约记录
INSERT INTO `member_course` (`id`, `member_id`, `member_name`, `course_id`, `course_name`, `date`, `time`, `status`, `check_in`, `create_time`) VALUES
(1, 4, '谢佳霖', 1, '瑜伽课', '2026-03-23', '18:00-19:00', 1, 0, '2026-03-20 10:00:00'),
(2, 4, '谢佳霖', 2, '动感单车', '2026-03-23', '19:00-20:00', 1, 0, '2026-03-20 10:05:00'),
(3, 5, '张三', 1, '瑜伽课', '2026-03-23', '18:00-19:00', 1, 0, '2026-03-19 14:00:00'),
(4, 6, '李明', 2, '动感单车', '2026-03-23', '19:00-20:00', 1, 0, '2026-03-19 15:00:00'),
(5, 7, '王芳', 1, '瑜伽课', '2026-03-23', '18:00-19:00', 1, 0, '2026-03-18 09:00:00'),
(6, 8, '赵强', 3, '普拉提', '2026-03-24', '10:00-11:00', 1, 0, '2026-03-18 10:00:00'),
(7, 9, '刘洋', 2, '动感单车', '2026-03-23', '19:00-20:00', 1, 0, '2026-03-17 11:00:00'),
(8, 10, '陈静', 4, '拳击训练', '2026-03-24', '14:00-15:00', 1, 0, '2026-03-17 12:00:00'),
(9, 11, '周杰', 1, '瑜伽课', '2026-03-23', '18:00-19:00', 1, 0, '2026-03-16 13:00:00'),
(10, 12, '吴敏', 3, '普拉提', '2026-03-24', '10:00-11:00', 1, 0, '2026-03-16 14:00:00'),
(11, 13, '郑华', 2, '动感单车', '2026-03-23', '19:00-20:00', 2, 1, '2026-03-15 15:00:00'),
(12, 14, '孙丽', 1, '瑜伽课', '2026-03-23', '18:00-19:00', 2, 1, '2026-03-15 16:00:00'),
(13, 15, '黄伟', 4, '拳击训练', '2026-03-24', '14:00-15:00', 1, 0, '2026-03-14 17:00:00'),
(14, 16, '许娜', 3, '普拉提', '2026-03-24', '10:00-11:00', 1, 0, '2026-03-14 18:00:00'),
(15, 17, '朱峰', 2, '动感单车', '2026-03-23', '19:00-20:00', 1, 0, '2026-03-13 19:00:00'),
(16, 18, '罗琳', 1, '瑜伽课', '2026-03-23', '18:00-19:00', 1, 0, '2026-03-13 20:00:00'),
(17, 19, '梁涛', 4, '拳击训练', '2026-03-24', '14:00-15:00', 2, 1, '2026-03-12 08:00:00'),
(18, 20, '宋雪', 3, '普拉提', '2026-03-24', '10:00-11:00', 1, 0, '2026-03-12 09:00:00'),
(19, 21, '谢晋', 2, '动感单车', '2026-03-23', '19:00-20:00', 1, 0, '2026-03-11 10:00:00'),
(20, 22, '唐欣', 1, '瑜伽课', '2026-03-23', '18:00-19:00', 1, 0, '2026-03-11 11:00:00'),
(21, 23, '韩冰', 3, '普拉提', '2026-03-24', '10:00-11:00', 1, 0, '2026-03-10 12:00:00'),
(22, 4, '谢佳霖', 3, '普拉提', '2026-03-20', '10:00-11:00', 2, 1, '2026-03-05 13:00:00'),
(23, 5, '张三', 4, '拳击训练', '2026-03-21', '14:00-15:00', 2, 1, '2026-03-06 14:00:00'),
(24, 6, '李明', 1, '瑜伽课', '2026-03-19', '18:00-19:00', 2, 1, '2026-03-04 15:00:00'),
(25, 7, '王芳', 2, '动感单车', '2026-03-18', '19:00-20:00', 2, 1, '2026-03-03 16:00:00');


-- 插入租借记录
INSERT INTO `rental` (`id`, `member_id`, `member_name`, `equipment_id`, `equipment_name`, `apply_date`, `status`, `reason`) VALUES
(1, 4, '谢佳霖', 2, '哑铃套装', '2026-03-22', 0, '家中锻炼使用');

-- 插入报修记录
INSERT INTO `repair` (`id`, `equipment_id`, `equipment_name`, `reporter_id`, `reporter_name`, `report_date`, `status`, `description`) VALUES
(1, 5, '卧推架', 3, '王教练', '2026-03-21', 0, '支架螺丝松动，存在安全隐患');

-- 插入评价记录
INSERT INTO `evaluation` (`id`, `course_id`, `course_name`, `member_id`, `member_name`, `coach_id`, `coach_name`, `date`, `content`, `score`) VALUES
(1, 1, '瑜伽课', 4, '谢佳霖', 2, '李教练', '2026-03-20', '学员进步很快，体式掌握良好', 5);

-- 通知表
CREATE TABLE IF NOT EXISTS `notification` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '接收人userId',
  `title` varchar(100) NOT NULL COMMENT '通知标题',
  `content` varchar(500) DEFAULT NULL COMMENT '通知内容',
  `is_read` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否已读: 0-未读 1-已读',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知表';

-- Flyway 迁移历史：标记 V1 已完成，避免启动时重复执行（deleted字段已包含在建表语句中）
CREATE TABLE IF NOT EXISTS `flyway_schema_history` (
  `installed_rank` int NOT NULL,
  `version` varchar(50) DEFAULT NULL,
  `description` varchar(200) NOT NULL,
  `type` varchar(20) NOT NULL,
  `script` varchar(1000) NOT NULL,
  `checksum` int DEFAULT NULL,
  `installed_by` varchar(100) NOT NULL,
  `installed_on` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `execution_time` int NOT NULL,
  `success` tinyint(1) NOT NULL,
  PRIMARY KEY (`installed_rank`),
  KEY `flyway_schema_history_s_idx` (`success`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `flyway_schema_history` (`installed_rank`, `version`, `description`, `type`, `script`, `checksum`, `installed_by`, `installed_on`, `execution_time`, `success`) VALUES
(1, '1', 'add soft delete fields', 'SQL', 'V1__add_soft_delete_fields.sql', -1, 'init', NOW(), 0, 1);
