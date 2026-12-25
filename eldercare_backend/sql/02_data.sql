-- =============================================================
-- 养老院综合服务系统 演示数据脚本（可重复执行）
-- 说明：全部为虚构演示数据，密码统一为 123456（BCrypt 加密）
--       通过显式主键 + ON DUPLICATE KEY UPDATE 实现幂等，
--       重复执行不会产生重复数据、不报错。
-- 依赖：需先执行 01_schema.sql（及旧库升级时的 03_migration.sql）
-- =============================================================

USE `eldercare`;
SET NAMES utf8mb4;

-- ---------------------------------------------------------------
-- 1. 系统用户（管理员 / 家属 / 护工）
-- 密码均为：123456
-- BCrypt 哈希：$2a$10$CmO6EvHMsnwEowk1P0O.s.aKajbBjs9ERgg55VpPVDG120gxqeZ0W
-- ---------------------------------------------------------------
INSERT INTO `sys_user` (`id`, `username`, `password`, `real_name`, `phone`, `role`, `status`) VALUES
(1, 'admin',       '$2a$10$CmO6EvHMsnwEowk1P0O.s.aKajbBjs9ERgg55VpPVDG120gxqeZ0W', '系统管理员', '13800000001', 0, 1),
(2, 'family01',    '$2a$10$CmO6EvHMsnwEowk1P0O.s.aKajbBjs9ERgg55VpPVDG120gxqeZ0W', '张伟',       '13800000002', 1, 1),
(3, 'family02',    '$2a$10$CmO6EvHMsnwEowk1P0O.s.aKajbBjs9ERgg55VpPVDG120gxqeZ0W', '李娜',       '13800000003', 1, 1),
(4, 'caregiver01', '$2a$10$CmO6EvHMsnwEowk1P0O.s.aKajbBjs9ERgg55VpPVDG120gxqeZ0W', '王芳',       '13800000004', 2, 1),
(5, 'caregiver02', '$2a$10$CmO6EvHMsnwEowk1P0O.s.aKajbBjs9ERgg55VpPVDG120gxqeZ0W', '刘洋',       '13800000005', 2, 1)
ON DUPLICATE KEY UPDATE
    `password` = VALUES(`password`),
    `real_name` = VALUES(`real_name`),
    `phone` = VALUES(`phone`),
    `role` = VALUES(`role`),
    `status` = VALUES(`status`);

-- ---------------------------------------------------------------
-- 2. 老人信息（status：1-在住；care_level：护理等级；diet_taboo：饮食禁忌）
-- ---------------------------------------------------------------
INSERT INTO `elder` (`id`, `name`, `gender`, `age`, `id_card`, `phone`, `birth_date`, `medical_history`, `allergy`, `diet_taboo`, `emergency_contact`, `emergency_phone`, `health_level`, `care_level`, `status`) VALUES
(1, '张建国', 1, 78, '110101194601011234', NULL, '1946-01-01', '高血压、糖尿病', '无', '低盐低糖饮食', '张伟', '13800000002', 2, 2, 1),
(2, '王秀英', 2, 82, '110101194201022345', NULL, '1942-01-02', '冠心病', '青霉素', '低脂、易消化饮食', '李娜', '13800000003', 3, 3, 1),
(3, '李德全', 1, 75, '110101194901033456', NULL, '1949-01-03', '高血压', '无', '低盐饮食', '李娜', '13800000003', 1, 1, 1),
(4, '赵桂兰', 2, 80, '110101194401044567', NULL, '1944-01-04', '骨质疏松', '无', '高钙饮食，忌辛辣', '张伟', '13800000002', 2, 2, 1)
ON DUPLICATE KEY UPDATE
    `name` = VALUES(`name`), `gender` = VALUES(`gender`), `age` = VALUES(`age`),
    `id_card` = VALUES(`id_card`), `phone` = VALUES(`phone`), `birth_date` = VALUES(`birth_date`),
    `medical_history` = VALUES(`medical_history`), `allergy` = VALUES(`allergy`), `diet_taboo` = VALUES(`diet_taboo`),
    `emergency_contact` = VALUES(`emergency_contact`), `emergency_phone` = VALUES(`emergency_phone`),
    `health_level` = VALUES(`health_level`), `care_level` = VALUES(`care_level`), `status` = VALUES(`status`);

-- ---------------------------------------------------------------
-- 3. 家属-老人绑定关系
-- ---------------------------------------------------------------
INSERT INTO `family_elder` (`id`, `user_id`, `elder_id`, `relation`, `is_primary`) VALUES
(1, 2, 1, '父子', 1),
(2, 2, 4, '母子', 0),
(3, 3, 2, '母女', 1),
(4, 3, 3, '父女', 1)
ON DUPLICATE KEY UPDATE
    `user_id` = VALUES(`user_id`), `elder_id` = VALUES(`elder_id`),
    `relation` = VALUES(`relation`), `is_primary` = VALUES(`is_primary`);

-- ---------------------------------------------------------------
-- 4. 房间
-- ---------------------------------------------------------------
INSERT INTO `room` (`id`, `room_no`, `floor`, `room_type`, `capacity`, `price_per_month`, `status`) VALUES
(1, '101', 1, 1, 1, 5000.00, 1),
(2, '102', 1, 2, 2, 4200.00, 1),
(3, '201', 2, 1, 1, 5200.00, 1),
(4, '202', 2, 2, 2, 4500.00, 1)
ON DUPLICATE KEY UPDATE
    `room_no` = VALUES(`room_no`), `floor` = VALUES(`floor`), `room_type` = VALUES(`room_type`),
    `capacity` = VALUES(`capacity`), `price_per_month` = VALUES(`price_per_month`), `status` = VALUES(`status`);

-- ---------------------------------------------------------------
-- 5. 床位
-- ---------------------------------------------------------------
INSERT INTO `bed` (`id`, `room_id`, `bed_no`, `status`, `elder_id`) VALUES
(1, 1, '101-1', 1, 1),
(2, 2, '102-1', 1, 2),
(3, 2, '102-2', 1, 3),
(4, 3, '201-1', 0, NULL),
(5, 4, '202-1', 1, 4),
(6, 4, '202-2', 0, NULL)
ON DUPLICATE KEY UPDATE
    `room_id` = VALUES(`room_id`), `bed_no` = VALUES(`bed_no`),
    `status` = VALUES(`status`), `elder_id` = VALUES(`elder_id`);

-- ---------------------------------------------------------------
-- 6. 护工-老人照护分配
-- ---------------------------------------------------------------
INSERT INTO `caregiver_assignment` (`id`, `caregiver_id`, `elder_id`, `assign_date`, `status`) VALUES
(1, 4, 1, '2026-12-01', 1),
(2, 4, 2, '2026-12-01', 1),
(3, 5, 3, '2026-12-01', 1),
(4, 5, 4, '2026-12-01', 1)
ON DUPLICATE KEY UPDATE
    `caregiver_id` = VALUES(`caregiver_id`), `elder_id` = VALUES(`elder_id`),
    `assign_date` = VALUES(`assign_date`), `status` = VALUES(`status`);

-- ---------------------------------------------------------------
-- 7. 入住申请
-- ---------------------------------------------------------------
INSERT INTO `admission_application` (`id`, `elder_id`, `applicant_id`, `room_id`, `bed_id`, `expected_date`, `status`, `remark`, `review_time`, `reviewer_id`) VALUES
(1, 4, 2, 4, 5, '2026-11-20', 3, '已办理入住', '2026-11-18 10:00:00', 1)
ON DUPLICATE KEY UPDATE
    `elder_id` = VALUES(`elder_id`), `applicant_id` = VALUES(`applicant_id`), `room_id` = VALUES(`room_id`),
    `bed_id` = VALUES(`bed_id`), `expected_date` = VALUES(`expected_date`), `status` = VALUES(`status`),
    `remark` = VALUES(`remark`), `review_time` = VALUES(`review_time`), `reviewer_id` = VALUES(`reviewer_id`);

-- ---------------------------------------------------------------
-- 8. 服务申请（含老人外出/退住走此表的示例）
-- ---------------------------------------------------------------
INSERT INTO `service_application` (`id`, `elder_id`, `applicant_id`, `service_type`, `title`, `content`, `status`, `handler_id`, `handle_time`) VALUES
(1, 1, 2, 1, '送餐服务申请', '老人行动不便，需要每日送餐到房间', 2, 4, '2026-12-20 11:30:00'),
(2, 2, 3, 3, '就医陪同申请', '每周三下午需要陪同到社区医院复查', 1, 4, NULL),
(3, 3, 3, 5, '临时外出申请', '老人申请周末回家与子女团聚', 1, NULL, NULL)
ON DUPLICATE KEY UPDATE
    `elder_id` = VALUES(`elder_id`), `applicant_id` = VALUES(`applicant_id`), `service_type` = VALUES(`service_type`),
    `title` = VALUES(`title`), `content` = VALUES(`content`), `status` = VALUES(`status`),
    `handler_id` = VALUES(`handler_id`), `handle_time` = VALUES(`handle_time`);

-- ---------------------------------------------------------------
-- 9. 护理记录
-- ---------------------------------------------------------------
INSERT INTO `care_record` (`id`, `elder_id`, `caregiver_id`, `care_type`, `content`, `care_time`) VALUES
(1, 1, 4, 1, '协助起床、洗漱、测量血压', '2026-12-24 07:30:00'),
(2, 1, 4, 2, '提醒并协助服用降压药', '2026-12-24 12:00:00'),
(3, 2, 4, 3, '协助进行肢体康复训练 30 分钟', '2026-12-24 15:00:00'),
(4, 3, 5, 4, '陪同用餐，注意低盐饮食', '2026-12-24 12:00:00')
ON DUPLICATE KEY UPDATE
    `elder_id` = VALUES(`elder_id`), `caregiver_id` = VALUES(`caregiver_id`),
    `care_type` = VALUES(`care_type`), `content` = VALUES(`content`), `care_time` = VALUES(`care_time`);

-- ---------------------------------------------------------------
-- 10. 健康档案
-- ---------------------------------------------------------------
INSERT INTO `health_record` (`id`, `elder_id`, `blood_pressure`, `heart_rate`, `blood_sugar`, `temperature`, `weight`, `record_time`, `recorder_id`, `remark`) VALUES
(1, 1, '145/90', 78, 6.8, 36.5, 65.00, '2026-12-24 07:35:00', 4, '血压偏高，注意监测'),
(2, 2, '130/80', 72, 5.5, 36.6, 55.00, '2026-12-24 07:40:00', 4, '正常'),
(3, 3, '125/78', 70, 5.2, 36.5, 68.00, '2026-12-24 07:45:00', 5, '正常'),
(4, 4, '135/85', 75, 5.8, 36.4, 60.00, '2026-12-24 07:50:00', 5, '正常')
ON DUPLICATE KEY UPDATE
    `elder_id` = VALUES(`elder_id`), `blood_pressure` = VALUES(`blood_pressure`), `heart_rate` = VALUES(`heart_rate`),
    `blood_sugar` = VALUES(`blood_sugar`), `temperature` = VALUES(`temperature`), `weight` = VALUES(`weight`),
    `record_time` = VALUES(`record_time`), `recorder_id` = VALUES(`recorder_id`), `remark` = VALUES(`remark`);

-- ---------------------------------------------------------------
-- 11. 健康预警
-- ---------------------------------------------------------------
INSERT INTO `health_alert` (`id`, `elder_id`, `alert_type`, `level`, `content`, `status`, `handler_id`, `handle_time`) VALUES
(1, 1, 1, 2, '收缩压 145mmHg 超过正常范围，请关注', 1, 4, '2026-12-24 08:00:00')
ON DUPLICATE KEY UPDATE
    `elder_id` = VALUES(`elder_id`), `alert_type` = VALUES(`alert_type`), `level` = VALUES(`level`),
    `content` = VALUES(`content`), `status` = VALUES(`status`), `handler_id` = VALUES(`handler_id`), `handle_time` = VALUES(`handle_time`);

-- ---------------------------------------------------------------
-- 12. 周食谱（全院统一，不绑定单个老人）
--     week_start 为本周周一，weekday 1-7 代表周一至周日
-- ---------------------------------------------------------------
INSERT INTO `meal_plan` (`id`, `week_start`, `weekday`, `meal_type`, `menu`, `note`) VALUES
(1, '2026-12-21', 1, 1, '小米粥、水煮蛋、全麦面包', '低盐'),
(2, '2026-12-21', 1, 2, '清蒸鱼、清炒时蔬、米饭', '营养均衡'),
(3, '2026-12-21', 1, 3, '瘦肉粥、蒸蛋羹、凉拌黄瓜', '易消化'),
(4, '2026-12-21', 2, 2, '红烧鸡块、西兰花、杂粮饭', '高蛋白'),
(5, '2026-12-21', 3, 2, '番茄牛腩、青菜、米饭', '补铁'),
(6, '2026-12-21', 5, 2, '清蒸鲈鱼、豆腐、小米饭', '低脂高钙')
ON DUPLICATE KEY UPDATE
    `week_start` = VALUES(`week_start`), `weekday` = VALUES(`weekday`),
    `meal_type` = VALUES(`meal_type`), `menu` = VALUES(`menu`), `note` = VALUES(`note`);

-- ---------------------------------------------------------------
-- 13. 公告
-- ---------------------------------------------------------------
INSERT INTO `announcement` (`id`, `title`, `content`, `type`, `publisher_id`, `status`, `publish_time`) VALUES
(1, '关于元旦节日活动安排的通知', '元旦期间将举办文艺汇演和联欢活动，欢迎家属参加。', 2, 1, 1, '2026-12-20 09:00:00'),
(2, '冬季流感防控温馨提示', '请各位家属和护工注意老人保暖，减少外出，做好个人防护。', 1, 1, 1, '2026-12-22 09:00:00')
ON DUPLICATE KEY UPDATE
    `title` = VALUES(`title`), `content` = VALUES(`content`), `type` = VALUES(`type`),
    `publisher_id` = VALUES(`publisher_id`), `status` = VALUES(`status`), `publish_time` = VALUES(`publish_time`);

-- ---------------------------------------------------------------
-- 14. 护工请假申请（caregiver_user_id 为护工）
-- ---------------------------------------------------------------
INSERT INTO `leave_application` (`id`, `caregiver_user_id`, `leave_type`, `start_time`, `end_time`, `reason`, `status`, `reviewer_id`, `review_remark`, `review_time`) VALUES
(1, 4, 2, '2026-12-25 09:00:00', '2026-12-25 18:00:00', '身体不适，需就医休息', 1, 1, '同意，注意休息', '2026-12-24 10:00:00'),
(2, 5, 3, '2026-12-28 09:00:00', '2026-12-30 18:00:00', '年假休息', 0, NULL, NULL, NULL)
ON DUPLICATE KEY UPDATE
    `caregiver_user_id` = VALUES(`caregiver_user_id`), `leave_type` = VALUES(`leave_type`),
    `start_time` = VALUES(`start_time`), `end_time` = VALUES(`end_time`), `reason` = VALUES(`reason`),
    `status` = VALUES(`status`), `reviewer_id` = VALUES(`reviewer_id`),
    `review_remark` = VALUES(`review_remark`), `review_time` = VALUES(`review_time`);

-- ---------------------------------------------------------------
-- 15. 账单（费用明细：bed_fee + care_fee + meal_fee + other_fee = total）
-- ---------------------------------------------------------------
INSERT INTO `bill` (`id`, `bill_no`, `elder_id`, `bed_fee`, `care_fee`, `meal_fee`, `other_fee`, `total`, `paid_amount`, `bill_month`, `status`, `due_date`) VALUES
(1, 'B20261201001', 1, 3000.00, 1200.00, 600.00, 200.00, 5000.00, 5000.00, '2026-12', 2, '2026-12-10'),
(2, 'B20261201002', 2, 2500.00, 1000.00, 500.00, 200.00, 4200.00, 0.00, '2026-12', 0, '2026-12-31'),
(3, 'B20261201003', 3, 3200.00, 1000.00, 600.00, 400.00, 5200.00, 5200.00, '2026-12', 2, '2026-12-10'),
(4, 'B20261201004', 4, 2800.00, 1000.00, 500.00, 200.00, 4500.00, 2000.00, '2026-12', 1, '2026-12-31')
ON DUPLICATE KEY UPDATE
    `bill_no` = VALUES(`bill_no`), `elder_id` = VALUES(`elder_id`),
    `bed_fee` = VALUES(`bed_fee`), `care_fee` = VALUES(`care_fee`), `meal_fee` = VALUES(`meal_fee`),
    `other_fee` = VALUES(`other_fee`), `total` = VALUES(`total`), `paid_amount` = VALUES(`paid_amount`),
    `bill_month` = VALUES(`bill_month`), `status` = VALUES(`status`), `due_date` = VALUES(`due_date`);

-- ---------------------------------------------------------------
-- 16. 支付记录
-- ---------------------------------------------------------------
INSERT INTO `payment_record` (`id`, `bill_id`, `payer_id`, `amount`, `pay_type`, `status`, `pay_time`, `trade_no`) VALUES
(1, 1, 2, 5000.00, 1, 1, '2026-12-08 14:20:00', 'WX202612080001'),
(2, 3, 3, 5200.00, 2, 1, '2026-12-09 10:15:00', 'ALI202612090001'),
(3, 4, 2, 2000.00, 1, 1, '2026-12-20 16:30:00', 'WX202612200001')
ON DUPLICATE KEY UPDATE
    `bill_id` = VALUES(`bill_id`), `payer_id` = VALUES(`payer_id`), `amount` = VALUES(`amount`),
    `pay_type` = VALUES(`pay_type`), `status` = VALUES(`status`), `pay_time` = VALUES(`pay_time`), `trade_no` = VALUES(`trade_no`);

-- ---------------------------------------------------------------
-- 17. AI 对话记录（演示）
-- ---------------------------------------------------------------
INSERT INTO `ai_chat_record` (`id`, `user_id`, `elder_id`, `role`, `session_id`, `question`, `answer`, `data_scope`, `feedback`, `model`) VALUES
(1, 2, 1, 1, 'sess-0001', '老人高血压日常饮食需要注意什么？', '建议低盐低脂饮食，每日食盐摄入控制在 5g 以内，多吃新鲜蔬果和优质蛋白，避免油腻和腌制食品。', '老人健康档案、既往病史', 1, 'demo-llm'),
(2, 3, 2, 1, 'sess-0002', '老人晚上睡眠不好怎么办？', '建议保持规律作息，睡前避免饮浓茶咖啡，可适当进行放松活动，如泡脚、听轻音乐等，必要时请咨询医生。', '老人健康档案、护理记录', NULL, 'demo-llm')
ON DUPLICATE KEY UPDATE
    `user_id` = VALUES(`user_id`), `elder_id` = VALUES(`elder_id`), `role` = VALUES(`role`),
    `session_id` = VALUES(`session_id`), `question` = VALUES(`question`), `answer` = VALUES(`answer`),
    `data_scope` = VALUES(`data_scope`), `feedback` = VALUES(`feedback`), `model` = VALUES(`model`);

-- ---------------------------------------------------------------
-- 18. 系统操作日志（演示）
-- ---------------------------------------------------------------
INSERT INTO `sys_operation_log` (`id`, `user_id`, `username`, `module`, `operation`, `method`, `ip`, `status`, `cost_time`) VALUES
(1, 1, 'admin', '用户管理', '新增家属账号 family01', 'POST /api/user', '127.0.0.1', 1, 120),
(2, 1, 'admin', '老人管理', '新增老人信息 张建国', 'POST /api/elder', '127.0.0.1', 1, 98)
ON DUPLICATE KEY UPDATE
    `user_id` = VALUES(`user_id`), `username` = VALUES(`username`), `module` = VALUES(`module`),
    `operation` = VALUES(`operation`), `method` = VALUES(`method`), `ip` = VALUES(`ip`),
    `status` = VALUES(`status`), `cost_time` = VALUES(`cost_time`);

-- =============================================================
-- 演示数据插入完成
-- =============================================================
