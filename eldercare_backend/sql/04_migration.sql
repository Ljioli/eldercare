-- =============================================================
-- 养老院综合服务系统 增量迁移脚本（模块2：老人档案/入住申请/床位分配）
-- 说明：对已存在的 admission_application 表做字段变更。
--       - elder_id 由 NOT NULL 改为可空（审核通过前尚无老人档案）
--       - 新增老人信息字段（提交申请时承载，审核通过后自动建档回填）
--       - 新增 reject_reason（驳回原因）
--       使用 INFORMATION_SCHEMA 判断，可安全重复执行。
-- =============================================================

USE `eldercare`;

-- ---------------------------------------------------------------
-- 1. elder_id 改为可空
--    注意：先删除外键约束（若存在），再改列，否则 NOT NULL -> NULL 可改，
--    但外键约束存在时删除列定义会受限；这里仅改可空性，外键保留。
--    MySQL 中把 NOT NULL 改为 NULL 不影响外键，直接 MODIFY 即可。
-- ---------------------------------------------------------------
ALTER TABLE `admission_application`
    MODIFY COLUMN `elder_id` BIGINT DEFAULT NULL COMMENT '申请入住的老人ID（elder.id），提交时为空，审核通过后自动建档回填';

-- ---------------------------------------------------------------
-- 2. 新增老人信息字段
-- ---------------------------------------------------------------
-- 老人姓名
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'admission_application' AND COLUMN_NAME = 'elder_name') = 0,
    'ALTER TABLE `admission_application` ADD COLUMN `elder_name` VARCHAR(64) NOT NULL DEFAULT '''' COMMENT ''老人姓名'' AFTER `applicant_id`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 性别
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'admission_application' AND COLUMN_NAME = 'gender') = 0,
    'ALTER TABLE `admission_application` ADD COLUMN `gender` TINYINT NOT NULL DEFAULT 1 COMMENT ''老人性别：1-男 2-女'' AFTER `elder_name`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 出生日期
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'admission_application' AND COLUMN_NAME = 'birth_date') = 0,
    'ALTER TABLE `admission_application` ADD COLUMN `birth_date` DATE DEFAULT NULL COMMENT ''老人出生日期'' AFTER `gender`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 护理等级
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'admission_application' AND COLUMN_NAME = 'care_level') = 0,
    'ALTER TABLE `admission_application` ADD COLUMN `care_level` TINYINT DEFAULT 1 COMMENT ''护理等级：1-一级护理 2-二级护理 3-三级护理 4-特级护理'' AFTER `birth_date`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 饮食禁忌
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'admission_application' AND COLUMN_NAME = 'diet_taboo') = 0,
    'ALTER TABLE `admission_application` ADD COLUMN `diet_taboo` TEXT DEFAULT NULL COMMENT ''饮食禁忌'' AFTER `care_level`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 既往病史
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'admission_application' AND COLUMN_NAME = 'medical_history') = 0,
    'ALTER TABLE `admission_application` ADD COLUMN `medical_history` TEXT DEFAULT NULL COMMENT ''既往病史'' AFTER `diet_taboo`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 紧急联系人
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'admission_application' AND COLUMN_NAME = 'emergency_contact') = 0,
    'ALTER TABLE `admission_application` ADD COLUMN `emergency_contact` VARCHAR(64) DEFAULT NULL COMMENT ''紧急联系人姓名'' AFTER `medical_history`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 紧急联系电话
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'admission_application' AND COLUMN_NAME = 'emergency_phone') = 0,
    'ALTER TABLE `admission_application` ADD COLUMN `emergency_phone` VARCHAR(20) DEFAULT NULL COMMENT ''紧急联系电话'' AFTER `emergency_contact`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 驳回原因
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'eldercare' AND TABLE_NAME = 'admission_application' AND COLUMN_NAME = 'reject_reason') = 0,
    'ALTER TABLE `admission_application` ADD COLUMN `reject_reason` VARCHAR(500) DEFAULT NULL COMMENT ''驳回原因（拒绝时必填）'' AFTER `status`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 更新表注释
ALTER TABLE `admission_application` COMMENT '入住申请表（家属提交老人入住申请，审核通过自动建档）';

-- =============================================================
-- 模块2 迁移脚本完成
-- =============================================================
