-- =============================================================
-- 养老院综合服务系统 数据库建表脚本
-- 数据库：eldercare
-- 字符集：utf8mb4
-- 说明：本脚本可重复执行（CREATE TABLE IF NOT EXISTS，不删除已有数据）
--       字段变更请使用增量迁移脚本 03_migration.sql
-- 表数量：18 张
-- =============================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `eldercare` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `eldercare`;

-- ---------------------------------------------------------------
-- 表 01：sys_user 系统用户表
-- 说明：三类角色（管理员 ADMIN / 家属 FAMILY / 护工 CAREGIVER）
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `sys_user` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username`      VARCHAR(64)  NOT NULL COMMENT '登录账号（唯一）',
    `password`      VARCHAR(128) NOT NULL COMMENT '密码（BCrypt 加密）',
    `real_name`     VARCHAR(64)  DEFAULT NULL COMMENT '真实姓名',
    `phone`         VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    `role`          TINYINT      NOT NULL COMMENT '角色：0-管理员 1-家属 2-护工',
    `avatar`        VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `status`        TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    `last_login_time` DATETIME   DEFAULT NULL COMMENT '最后登录时间',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_role` (`role`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表（管理员/家属/护工）';

-- ---------------------------------------------------------------
-- 表 02：elder 老人信息表
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `elder` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `name`          VARCHAR(64)  NOT NULL COMMENT '老人姓名',
    `gender`        TINYINT      NOT NULL DEFAULT 1 COMMENT '性别：1-男 2-女',
    `age`           INT          DEFAULT NULL COMMENT '年龄',
    `id_card`       VARCHAR(32)  DEFAULT NULL COMMENT '身份证号',
    `phone`         VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
    `birth_date`    DATE         DEFAULT NULL COMMENT '出生日期',
    `medical_history` TEXT       DEFAULT NULL COMMENT '既往病史',
    `allergy`       TEXT         DEFAULT NULL COMMENT '过敏史',
    `diet_taboo`    TEXT         DEFAULT NULL COMMENT '饮食禁忌（如低盐、忌辛辣、忌海鲜等）',
    `emergency_contact` VARCHAR(64) DEFAULT NULL COMMENT '紧急联系人',
    `emergency_phone`   VARCHAR(20) DEFAULT NULL COMMENT '紧急联系电话',
    `health_level`  TINYINT      DEFAULT 1 COMMENT '健康等级：1-自理 2-半自理 3-不能自理',
    `care_level`    TINYINT      DEFAULT 1 COMMENT '护理等级：1-一级护理 2-二级护理 3-三级护理 4-特级护理',
    `status`        TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0-待入住 1-在住 2-外出 3-退住',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_name` (`name`),
    KEY `idx_status` (`status`),
    KEY `idx_care_level` (`care_level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='老人信息表';

-- ---------------------------------------------------------------
-- 表 03：family_elder 家属-老人绑定关系表
-- 说明：一个家属可绑定多位老人，一位老人可关联多位家属（多对多）
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `family_elder` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id`       BIGINT       NOT NULL COMMENT '家属用户ID（sys_user.id）',
    `elder_id`      BIGINT       NOT NULL COMMENT '老人ID（elder.id）',
    `relation`      VARCHAR(32)  DEFAULT NULL COMMENT '关系：父子/父女/母子/母女/配偶/其他',
    `is_primary`    TINYINT      DEFAULT 0 COMMENT '是否主要监护人：0-否 1-是',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_elder_id` (`elder_id`),
    CONSTRAINT `fk_family_elder_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`),
    CONSTRAINT `fk_family_elder_elder` FOREIGN KEY (`elder_id`) REFERENCES `elder` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='家属-老人绑定关系表';

-- ---------------------------------------------------------------
-- 表 04：room 房间表
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `room` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `room_no`       VARCHAR(32)  NOT NULL COMMENT '房间号（唯一）',
    `floor`         INT          DEFAULT NULL COMMENT '楼层',
    `room_type`     TINYINT      DEFAULT 1 COMMENT '房型：1-单人间 2-双人间 3-三人间 4-多人间',
    `capacity`      INT          DEFAULT 1 COMMENT '可容纳床位数',
    `price_per_month` DECIMAL(10,2) DEFAULT NULL COMMENT '每月收费标准（元）',
    `status`        TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：0-停用 1-可用 2-已满',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_room_no` (`room_no`),
    KEY `idx_floor` (`floor`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='房间表';

-- ---------------------------------------------------------------
-- 表 05：bed 床位表
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `bed` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `room_id`       BIGINT       NOT NULL COMMENT '所属房间ID（room.id）',
    `bed_no`        VARCHAR(32)  NOT NULL COMMENT '床位号',
    `status`        TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0-空闲 1-已入住 2-维修中',
    `elder_id`      BIGINT       DEFAULT NULL COMMENT '当前入住老人ID（elder.id），空闲为NULL',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_room_id` (`room_id`),
    KEY `idx_status` (`status`),
    KEY `idx_elder_id` (`elder_id`),
    CONSTRAINT `fk_bed_room` FOREIGN KEY (`room_id`) REFERENCES `room` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='床位表';

-- ---------------------------------------------------------------
-- 表 06：caregiver_assignment 护工-老人照护分配表
-- 说明：一名护工可负责多位老人，一位老人可有多名护工（多对多）
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `caregiver_assignment` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `caregiver_id`  BIGINT       NOT NULL COMMENT '护工用户ID（sys_user.id）',
    `elder_id`      BIGINT       NOT NULL COMMENT '老人ID（elder.id）',
    `assign_date`   DATE         DEFAULT NULL COMMENT '分配日期',
    `status`        TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：0-已解除 1-照护中',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_caregiver_id` (`caregiver_id`),
    KEY `idx_elder_id` (`elder_id`),
    KEY `idx_status` (`status`),
    CONSTRAINT `fk_assignment_caregiver` FOREIGN KEY (`caregiver_id`) REFERENCES `sys_user` (`id`),
    CONSTRAINT `fk_assignment_elder` FOREIGN KEY (`elder_id`) REFERENCES `elder` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='护工-老人照护分配表';

-- ---------------------------------------------------------------
-- 表 07：admission_application 入住申请表
-- 说明：老人入住申请由家属提交；老人外出/退住走 service_application，不在此表
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `admission_application` (
    `id`               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `elder_id`         BIGINT       DEFAULT NULL COMMENT '申请入住的老人ID（elder.id），提交时为空，审核通过后自动建档回填',
    `applicant_id`     BIGINT       NOT NULL COMMENT '申请人家属用户ID（sys_user.id）',
    `elder_name`       VARCHAR(64)  NOT NULL COMMENT '老人姓名',
    `gender`           TINYINT      NOT NULL DEFAULT 1 COMMENT '老人性别：1-男 2-女',
    `birth_date`       DATE         DEFAULT NULL COMMENT '老人出生日期',
    `care_level`       TINYINT      DEFAULT 1 COMMENT '护理等级：1-一级护理 2-二级护理 3-三级护理 4-特级护理',
    `diet_taboo`       TEXT         DEFAULT NULL COMMENT '饮食禁忌',
    `medical_history`  TEXT         DEFAULT NULL COMMENT '既往病史',
    `emergency_contact` VARCHAR(64) DEFAULT NULL COMMENT '紧急联系人姓名',
    `emergency_phone`  VARCHAR(20)  DEFAULT NULL COMMENT '紧急联系电话',
    `room_id`          BIGINT       DEFAULT NULL COMMENT '意向房间ID（room.id）',
    `bed_id`           BIGINT       DEFAULT NULL COMMENT '意向床位ID（bed.id）',
    `expected_date`    DATE         DEFAULT NULL COMMENT '期望入住日期',
    `status`           TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0-待审核 1-已通过 2-已驳回 3-已入住',
    `reject_reason`    VARCHAR(500) DEFAULT NULL COMMENT '驳回原因（拒绝时必填）',
    `remark`           VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `review_time`      DATETIME     DEFAULT NULL COMMENT '审核时间',
    `reviewer_id`      BIGINT       DEFAULT NULL COMMENT '审核人管理员ID（sys_user.id）',
    `create_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_elder_id` (`elder_id`),
    KEY `idx_applicant_id` (`applicant_id`),
    KEY `idx_status` (`status`),
    CONSTRAINT `fk_admission_elder` FOREIGN KEY (`elder_id`) REFERENCES `elder` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入住申请表（家属提交老人入住申请，审核通过自动建档）';

-- ---------------------------------------------------------------
-- 表 08：service_application 服务申请/工单表
-- 说明：家属或老人提交的各类服务申请（送餐/保洁/就医陪同/外出/退住等）
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `service_application` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `elder_id`      BIGINT       NOT NULL COMMENT '服务对象老人ID（elder.id）',
    `applicant_id`  BIGINT       NOT NULL COMMENT '申请人用户ID（sys_user.id）',
    `service_type`  TINYINT      NOT NULL COMMENT '服务类型：1-送餐 2-保洁 3-就医陪同 4-康复护理 5-外出申请 6-退住申请 7-其他',
    `title`         VARCHAR(128) NOT NULL COMMENT '申请标题',
    `content`       TEXT         DEFAULT NULL COMMENT '申请内容',
    `status`        TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0-待处理 1-处理中 2-已完成 3-已取消',
    `handler_id`    BIGINT       DEFAULT NULL COMMENT '处理人护工ID（sys_user.id）',
    `handle_time`   DATETIME     DEFAULT NULL COMMENT '处理时间',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_elder_id` (`elder_id`),
    KEY `idx_applicant_id` (`applicant_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='服务申请/工单表';

-- ---------------------------------------------------------------
-- 表 09：care_record 护理记录表
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `care_record` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `elder_id`      BIGINT       NOT NULL COMMENT '老人ID（elder.id）',
    `caregiver_id`  BIGINT       NOT NULL COMMENT '护工用户ID（sys_user.id）',
    `care_type`     TINYINT      NOT NULL COMMENT '护理类型：1-日常照护 2-用药提醒 3-康复训练 4-饮食照料 5-心理慰藉',
    `content`       TEXT         NOT NULL COMMENT '护理内容',
    `care_time`     DATETIME     NOT NULL COMMENT '护理时间',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_elder_id` (`elder_id`),
    KEY `idx_caregiver_id` (`caregiver_id`),
    KEY `idx_care_time` (`care_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='护理记录表';

-- ---------------------------------------------------------------
-- 表 10：health_record 健康档案表
-- 说明：记录老人血压、心率等健康指标
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `health_record` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `elder_id`      BIGINT       NOT NULL COMMENT '老人ID（elder.id）',
    `blood_pressure` VARCHAR(16) DEFAULT NULL COMMENT '血压（如 120/80）',
    `heart_rate`    INT          DEFAULT NULL COMMENT '心率（次/分）',
    `blood_sugar`   DECIMAL(5,1) DEFAULT NULL COMMENT '血糖（mmol/L）',
    `temperature`   DECIMAL(4,1) DEFAULT NULL COMMENT '体温（℃）',
    `weight`        DECIMAL(5,2) DEFAULT NULL COMMENT '体重（kg）',
    `record_time`   DATETIME     NOT NULL COMMENT '记录时间',
    `recorder_id`   BIGINT       DEFAULT NULL COMMENT '记录人用户ID（sys_user.id）',
    `remark`        VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_elder_id` (`elder_id`),
    KEY `idx_record_time` (`record_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='健康档案表';

-- ---------------------------------------------------------------
-- 表 11：health_alert 健康预警表
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `health_alert` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `elder_id`      BIGINT       NOT NULL COMMENT '老人ID（elder.id）',
    `alert_type`    TINYINT      NOT NULL COMMENT '预警类型：1-血压异常 2-心率异常 3-血糖异常 4-体温异常 5-其他',
    `level`         TINYINT      NOT NULL DEFAULT 1 COMMENT '预警级别：1-一般 2-较重 3-紧急',
    `content`       VARCHAR(500) NOT NULL COMMENT '预警内容',
    `status`        TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0-未处理 1-已处理 2-已忽略',
    `handler_id`    BIGINT       DEFAULT NULL COMMENT '处理人用户ID（sys_user.id）',
    `handle_time`   DATETIME     DEFAULT NULL COMMENT '处理时间',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_elder_id` (`elder_id`),
    KEY `idx_status` (`status`),
    KEY `idx_level` (`level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='健康预警表';

-- ---------------------------------------------------------------
-- 表 12：meal_plan 周食谱表
-- 说明：全院统一周食谱，不绑定单个老人；老人饮食禁忌在 elder.diet_taboo
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `meal_plan` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `week_start`    DATE         NOT NULL COMMENT '食谱起始日期（本周周一）',
    `weekday`       TINYINT      NOT NULL COMMENT '星期：1-周一 2-周二 3-周三 4-周四 5-周五 6-周六 7-周日',
    `meal_type`     TINYINT      NOT NULL COMMENT '餐次：1-早餐 2-午餐 3-晚餐 4-加餐',
    `menu`          VARCHAR(500) NOT NULL COMMENT '菜品内容',
    `note`          VARCHAR(255) DEFAULT NULL COMMENT '备注（营养说明等）',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_week_start` (`week_start`),
    KEY `idx_weekday` (`weekday`),
    KEY `idx_meal_type` (`meal_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='周食谱表';

-- ---------------------------------------------------------------
-- 表 13：announcement 公告表
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `announcement` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `title`         VARCHAR(128) NOT NULL COMMENT '公告标题',
    `content`       TEXT         NOT NULL COMMENT '公告内容',
    `type`          TINYINT      NOT NULL DEFAULT 1 COMMENT '公告类型：1-通知 2-活动 3-制度 4-紧急',
    `publisher_id`  BIGINT       NOT NULL COMMENT '发布人管理员ID（sys_user.id）',
    `status`        TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：0-已下架 1-已发布',
    `publish_time`  DATETIME     DEFAULT NULL COMMENT '发布时间',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_publisher_id` (`publisher_id`),
    KEY `idx_status` (`status`),
    KEY `idx_publish_time` (`publish_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- ---------------------------------------------------------------
-- 表 14：leave_application 护工请假申请表
-- 说明：护工请假，由管理员审核；老人外出/退住走 service_application
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `leave_application` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `caregiver_user_id` BIGINT   NOT NULL COMMENT '护工用户ID（sys_user.id）',
    `leave_type`    TINYINT      NOT NULL COMMENT '请假类型：1-事假 2-病假 3-年假 4-调休 5-其他',
    `start_time`    DATETIME     NOT NULL COMMENT '请假开始时间',
    `end_time`      DATETIME     NOT NULL COMMENT '请假结束时间',
    `reason`        VARCHAR(500) DEFAULT NULL COMMENT '请假事由',
    `status`        TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0-待审核 1-已批准 2-已驳回 3-已撤销',
    `reviewer_id`   BIGINT       DEFAULT NULL COMMENT '审核人管理员ID（sys_user.id）',
    `review_remark` VARCHAR(500) DEFAULT NULL COMMENT '审核意见',
    `review_time`   DATETIME     DEFAULT NULL COMMENT '审核时间',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_caregiver_user_id` (`caregiver_user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_start_time` (`start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='护工请假申请表';

-- ---------------------------------------------------------------
-- 表 15：bill 账单表
-- 说明：含费用明细，total = bed_fee + care_fee + meal_fee + other_fee
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `bill` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `bill_no`       VARCHAR(64)  NOT NULL COMMENT '账单编号（唯一）',
    `elder_id`      BIGINT       NOT NULL COMMENT '老人ID（elder.id）',
    `bed_fee`       DECIMAL(10,2) DEFAULT 0.00 COMMENT '床位费（元）',
    `care_fee`      DECIMAL(10,2) DEFAULT 0.00 COMMENT '护理费（元）',
    `meal_fee`      DECIMAL(10,2) DEFAULT 0.00 COMMENT '餐饮费（元）',
    `other_fee`     DECIMAL(10,2) DEFAULT 0.00 COMMENT '其他费用（元）',
    `total`         DECIMAL(10,2) NOT NULL COMMENT '账单总额（元）= 各费用之和',
    `paid_amount`   DECIMAL(10,2) DEFAULT 0.00 COMMENT '已支付金额（元）',
    `bill_month`    VARCHAR(7)   DEFAULT NULL COMMENT '账单所属月份（如 2026-12）',
    `status`        TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0-未支付 1-部分支付 2-已支付 3-已作废',
    `due_date`      DATE         DEFAULT NULL COMMENT '缴费截止日期',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_bill_no` (`bill_no`),
    KEY `idx_elder_id` (`elder_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='账单表（含费用明细）';

-- ---------------------------------------------------------------
-- 表 16：payment_record 支付记录表
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `payment_record` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `bill_id`       BIGINT       NOT NULL COMMENT '关联账单ID（bill.id）',
    `payer_id`      BIGINT       NOT NULL COMMENT '付款人家属用户ID（sys_user.id）',
    `amount`        DECIMAL(10,2) NOT NULL COMMENT '本次支付金额（元）',
    `pay_type`      TINYINT      NOT NULL DEFAULT 1 COMMENT '支付方式：1-微信 2-支付宝 3-线下转账 4-现金',
    `status`        TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：0-失败 1-成功',
    `pay_time`      DATETIME     DEFAULT NULL COMMENT '支付时间',
    `trade_no`      VARCHAR(64)  DEFAULT NULL COMMENT '第三方交易流水号',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_bill_id` (`bill_id`),
    KEY `idx_payer_id` (`payer_id`),
    KEY `idx_pay_time` (`pay_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付记录表';

-- ---------------------------------------------------------------
-- 表 17：ai_chat_record AI 对话记录表
-- 说明：记录与大模型 API 的交互（养老咨询等），本表不含任何 API Key
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `ai_chat_record` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id`       BIGINT       NOT NULL COMMENT '发起对话的用户ID（sys_user.id）',
    `elder_id`      BIGINT       DEFAULT NULL COMMENT '关联老人ID（elder.id），无关联老人时为NULL',
    `role`          TINYINT      NOT NULL DEFAULT 0 COMMENT '提问角色：0-管理员 1-家属 2-护工',
    `session_id`    VARCHAR(64)  DEFAULT NULL COMMENT '会话ID（用于多轮对话上下文）',
    `question`      TEXT         NOT NULL COMMENT '用户提问内容',
    `answer`        TEXT         DEFAULT NULL COMMENT 'AI 回答内容',
    `data_scope`    VARCHAR(500) DEFAULT NULL COMMENT '本次回答使用的数据范围说明（如：仅老人健康档案）',
    `feedback`      TINYINT      DEFAULT NULL COMMENT '用户反馈：1-满意 2-不满意，NULL-未反馈',
    `model`         VARCHAR(64)  DEFAULT NULL COMMENT '调用的大模型名称',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_elder_id` (`elder_id`),
    KEY `idx_session_id` (`session_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI 对话记录表';

-- ---------------------------------------------------------------
-- 表 18：sys_operation_log 系统操作日志表
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `sys_operation_log` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id`       BIGINT       DEFAULT NULL COMMENT '操作人用户ID（sys_user.id）',
    `username`      VARCHAR(64)  DEFAULT NULL COMMENT '操作人账号',
    `module`        VARCHAR(64)  DEFAULT NULL COMMENT '操作模块',
    `operation`     VARCHAR(128) DEFAULT NULL COMMENT '操作描述',
    `method`        VARCHAR(255) DEFAULT NULL COMMENT '请求方法',
    `params`        TEXT         DEFAULT NULL COMMENT '请求参数',
    `ip`            VARCHAR(64)  DEFAULT NULL COMMENT '操作IP',
    `status`        TINYINT      DEFAULT 1 COMMENT '状态：0-失败 1-成功',
    `error_msg`     TEXT         DEFAULT NULL COMMENT '异常信息',
    `cost_time`     BIGINT       DEFAULT NULL COMMENT '耗时（毫秒）',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_module` (`module`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统操作日志表';

-- =============================================================
-- 建表完成，共 18 张表
-- =============================================================
