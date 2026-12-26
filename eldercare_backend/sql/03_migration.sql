-- =============================================================
-- 养老院综合服务系统 增量迁移脚本（v0 -> 模块0复核修订版）
-- 说明：对已存在的旧表结构做字段变更。
--       使用 INFORMATION_SCHEMA 判断列是否存在，可安全重复执行。
-- 依赖：需先执行 01_schema.sql（新表直接建好，本脚本对旧表补充/调整字段）
-- =============================================================

USE `eldercare`;

-- ---------------------------------------------------------------
-- 1. elder 表：补充 care_level、diet_taboo 字段
-- ---------------------------------------------------------------
-- 添加 care_level（护理等级）
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'elder' AND COLUMN_NAME = 'care_level') = 0,
    'ALTER TABLE `elder` ADD COLUMN `care_level` TINYINT DEFAULT 1 COMMENT ''护理等级：1-一级护理 2-二级护理 3-三级护理 4-特级护理'' AFTER `health_level`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 添加 diet_taboo（饮食禁忌）
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'elder' AND COLUMN_NAME = 'diet_taboo') = 0,
    'ALTER TABLE `elder` ADD COLUMN `diet_taboo` TEXT COMMENT ''饮食禁忌（如低盐、忌辛辣、忌海鲜等）'' AFTER `allergy`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 为 care_level 建索引
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'elder' AND INDEX_NAME = 'idx_care_level') = 0,
    'ALTER TABLE `elder` ADD KEY `idx_care_level` (`care_level`)',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 修正 elder.status 默认值为 0（待入住）——模块1顺手修正，旧库默认值原为 2
ALTER TABLE `elder` MODIFY COLUMN `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-待入住 1-在住 2-外出 3-退住';

-- ---------------------------------------------------------------
-- 2. leave_application 表：由「老人外出申请」改为「护工请假申请」
--    说明：旧结构含 elder_id / applicant_id / review_time，
--         新结构需 caregiver_user_id / review_remark，删除 elder_id / applicant_id。
-- ---------------------------------------------------------------
-- 添加 caregiver_user_id
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'leave_application' AND COLUMN_NAME = 'caregiver_user_id') = 0,
    'ALTER TABLE `leave_application` ADD COLUMN `caregiver_user_id` BIGINT NOT NULL COMMENT ''护工用户ID（sys_user.id）'' AFTER `id`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 添加 review_remark
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'leave_application' AND COLUMN_NAME = 'review_remark') = 0,
    'ALTER TABLE `leave_application` ADD COLUMN `review_remark` VARCHAR(500) DEFAULT NULL COMMENT ''审核意见'' AFTER `reviewer_id`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 删除旧字段 elder_id（若存在）
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'leave_application' AND COLUMN_NAME = 'elder_id') > 0,
    'ALTER TABLE `leave_application` DROP COLUMN `elder_id`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 删除旧字段 applicant_id（若存在）
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'leave_application' AND COLUMN_NAME = 'applicant_id') > 0,
    'ALTER TABLE `leave_application` DROP COLUMN `applicant_id`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 为 caregiver_user_id 建索引
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'leave_application' AND INDEX_NAME = 'idx_caregiver_user_id') = 0,
    'ALTER TABLE `leave_application` ADD KEY `idx_caregiver_user_id` (`caregiver_user_id`)',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 删除旧索引 idx_elder_id、idx_applicant_id（若存在）
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'leave_application' AND INDEX_NAME = 'idx_elder_id') > 0,
    'ALTER TABLE `leave_application` DROP INDEX `idx_elder_id`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'leave_application' AND INDEX_NAME = 'idx_applicant_id') > 0,
    'ALTER TABLE `leave_application` DROP INDEX `idx_applicant_id`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ---------------------------------------------------------------
-- 3. meal_plan 表：由「按老人逐日记录」改为「周食谱」
--    说明：旧结构含 elder_id / meal_date / content / calorie / remark，
--         新结构需 week_start / weekday / menu / note，删除 elder_id。
--         若旧表已有逐老人数据，此处先清空（演示环境，无历史数据可保留）。
-- ---------------------------------------------------------------
-- 添加 week_start
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'meal_plan' AND COLUMN_NAME = 'week_start') = 0,
    'ALTER TABLE `meal_plan` ADD COLUMN `week_start` DATE NOT NULL COMMENT ''食谱起始日期（本周周一）'' AFTER `id`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 添加 weekday
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'meal_plan' AND COLUMN_NAME = 'weekday') = 0,
    'ALTER TABLE `meal_plan` ADD COLUMN `weekday` TINYINT NOT NULL COMMENT ''星期：1-周一 2-周二 3-周三 4-周四 5-周五 6-周六 7-周日'' AFTER `week_start`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 添加 menu
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'meal_plan' AND COLUMN_NAME = 'menu') = 0,
    'ALTER TABLE `meal_plan` ADD COLUMN `menu` VARCHAR(500) NOT NULL COMMENT ''菜品内容'' AFTER `meal_type`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 添加 note
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'meal_plan' AND COLUMN_NAME = 'note') = 0,
    'ALTER TABLE `meal_plan` ADD COLUMN `note` VARCHAR(255) DEFAULT NULL COMMENT ''备注（营养说明等）'' AFTER `menu`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 删除旧字段 elder_id（若存在）
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'meal_plan' AND COLUMN_NAME = 'elder_id') > 0,
    'ALTER TABLE `meal_plan` DROP COLUMN `elder_id`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 删除旧字段 content、calorie、remark（若存在，已被 menu/note 替代）
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'meal_plan' AND COLUMN_NAME = 'content') > 0,
    'ALTER TABLE `meal_plan` DROP COLUMN `content`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'meal_plan' AND COLUMN_NAME = 'calorie') > 0,
    'ALTER TABLE `meal_plan` DROP COLUMN `calorie`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'meal_plan' AND COLUMN_NAME = 'remark') > 0,
    'ALTER TABLE `meal_plan` DROP COLUMN `remark`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 删除旧字段 meal_date（若存在，被 week_start+weekday 替代）
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'meal_plan' AND COLUMN_NAME = 'meal_date') > 0,
    'ALTER TABLE `meal_plan` DROP COLUMN `meal_date`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 为新字段建索引
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'meal_plan' AND INDEX_NAME = 'idx_week_start') = 0,
    'ALTER TABLE `meal_plan` ADD KEY `idx_week_start` (`week_start`)',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'meal_plan' AND INDEX_NAME = 'idx_weekday') = 0,
    'ALTER TABLE `meal_plan` ADD KEY `idx_weekday` (`weekday`)',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 删除旧索引 idx_elder_id、idx_meal_date（若存在）
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'meal_plan' AND INDEX_NAME = 'idx_elder_id') > 0,
    'ALTER TABLE `meal_plan` DROP INDEX `idx_elder_id`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'meal_plan' AND INDEX_NAME = 'idx_meal_date') > 0,
    'ALTER TABLE `meal_plan` DROP INDEX `idx_meal_date`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ---------------------------------------------------------------
-- 4. bill 表：补充费用明细字段（bed_fee / care_fee / meal_fee / other_fee / total）
--    说明：旧结构含 amount / bill_type，新结构拆分明细。amount 保留兼容或删除。
-- ---------------------------------------------------------------
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'bill' AND COLUMN_NAME = 'bed_fee') = 0,
    'ALTER TABLE `bill` ADD COLUMN `bed_fee` DECIMAL(10,2) DEFAULT 0.00 COMMENT ''床位费（元）'' AFTER `elder_id`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'bill' AND COLUMN_NAME = 'care_fee') = 0,
    'ALTER TABLE `bill` ADD COLUMN `care_fee` DECIMAL(10,2) DEFAULT 0.00 COMMENT ''护理费（元）'' AFTER `bed_fee`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'bill' AND COLUMN_NAME = 'meal_fee') = 0,
    'ALTER TABLE `bill` ADD COLUMN `meal_fee` DECIMAL(10,2) DEFAULT 0.00 COMMENT ''餐饮费（元）'' AFTER `care_fee`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'bill' AND COLUMN_NAME = 'other_fee') = 0,
    'ALTER TABLE `bill` ADD COLUMN `other_fee` DECIMAL(10,2) DEFAULT 0.00 COMMENT ''其他费用（元）'' AFTER `meal_fee`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'bill' AND COLUMN_NAME = 'total') = 0,
    'ALTER TABLE `bill` ADD COLUMN `total` DECIMAL(10,2) NOT NULL COMMENT ''账单总额（元）= 各费用之和'' AFTER `other_fee`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 删除旧字段 amount（若存在，被 total 替代）
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'bill' AND COLUMN_NAME = 'amount') > 0,
    'ALTER TABLE `bill` DROP COLUMN `amount`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ---------------------------------------------------------------
-- 5. ai_chat_record 表：补充 elder_id、role、data_scope、feedback 字段
-- ---------------------------------------------------------------
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'ai_chat_record' AND COLUMN_NAME = 'elder_id') = 0,
    'ALTER TABLE `ai_chat_record` ADD COLUMN `elder_id` BIGINT DEFAULT NULL COMMENT ''关联老人ID（elder.id），无关联老人时为NULL'' AFTER `user_id`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'ai_chat_record' AND COLUMN_NAME = 'role') = 0,
    'ALTER TABLE `ai_chat_record` ADD COLUMN `role` TINYINT NOT NULL DEFAULT 0 COMMENT ''提问角色：0-管理员 1-家属 2-护工'' AFTER `elder_id`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'ai_chat_record' AND COLUMN_NAME = 'data_scope') = 0,
    'ALTER TABLE `ai_chat_record` ADD COLUMN `data_scope` VARCHAR(500) DEFAULT NULL COMMENT ''本次回答使用的数据范围说明'' AFTER `answer`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'ai_chat_record' AND COLUMN_NAME = 'feedback') = 0,
    'ALTER TABLE `ai_chat_record` ADD COLUMN `feedback` TINYINT DEFAULT NULL COMMENT ''用户反馈：1-满意 2-不满意，NULL-未反馈'' AFTER `data_scope`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 为 elder_id 建索引
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'ai_chat_record' AND INDEX_NAME = 'idx_elder_id') = 0,
    'ALTER TABLE `ai_chat_record` ADD KEY `idx_elder_id` (`elder_id`)',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- =============================================================
-- 迁移脚本完成
-- =============================================================
