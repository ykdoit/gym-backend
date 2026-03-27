-- =====================================================
-- 软删除字段迁移脚本
-- 用于为数据库表添加 deleted 字段以支持逻辑删除
-- =====================================================

USE gym_management;

-- 1. 给 user 表添加 deleted 字段
ALTER TABLE user
ADD COLUMN deleted INT DEFAULT 0 COMMENT '逻辑删除标记：0=未删除，1=已删除';

-- 2. 给 course 表添加 deleted 字段
ALTER TABLE course
ADD COLUMN deleted INT DEFAULT 0 COMMENT '逻辑删除标记：0=未删除，1=已删除';

-- 3. 给 equipment 表添加 deleted 字段
ALTER TABLE equipment
ADD COLUMN deleted INT DEFAULT 0 COMMENT '逻辑删除标记：0=未删除，1=已删除';

-- 4. 给 member_course 表添加 deleted 字段
ALTER TABLE member_course
ADD COLUMN deleted INT DEFAULT 0 COMMENT '逻辑删除标记：0=未删除，1=已删除';

-- =====================================================
-- 迁移完成
-- 说明：MyBatis-Plus 配置了逻辑删除后，所有带 @TableLogic
-- 注解的实体的删除操作将自动改为软删除（设置 deleted=1）
-- =====================================================
