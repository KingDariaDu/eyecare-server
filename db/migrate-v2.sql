-- ============================================================
-- eyecare 数据库 V2 迁移脚本（一期 → 企业级 V2）
-- 适用：已存在一期数据库（user / exam / appointment / result / message）
-- 用法：mysql -uroot -p --default-character-set=utf8mb4 < db/migrate-v2.sql
-- 注意：仅执行一次；执行前请备份数据库
-- ============================================================
USE eyecare;

SET NAMES utf8mb4;

-- 1) 用户表增加角色字段（RBAC）：USER 普通用户 / ADMIN 管理员
ALTER TABLE `user`
    ADD COLUMN role varchar(16) NOT NULL DEFAULT 'USER' COMMENT '角色 USER/ADMIN' AFTER email;
UPDATE `user` SET role = 'ADMIN' WHERE username = 'admin';
ALTER TABLE `user` ADD INDEX idx_user_phone (phone);

-- 2) 预约表：增加备注与审计时间；状态语义调整
--    旧：0待确认 1已确认 2已取消  →  新：0待确认 1已确认 2已完成 3已取消
ALTER TABLE appointment
    ADD COLUMN remark varchar(255) DEFAULT NULL COMMENT '用户备注' AFTER status,
    ADD COLUMN create_time datetime DEFAULT NULL COMMENT '创建时间',
    ADD COLUMN update_time datetime DEFAULT NULL COMMENT '更新时间';
UPDATE appointment SET status = 3 WHERE status = 2;
UPDATE appointment SET create_time = NOW(), update_time = NOW() WHERE create_time IS NULL;
ALTER TABLE appointment
    ADD INDEX idx_app_user_time (user_id, appointment_time),
    ADD INDEX idx_app_status (status);

-- 3) 检测结果：核心视力指标结构化（保留 data 扩展 JSON）+ 录入人 + 备注
ALTER TABLE `result`
    ADD COLUMN left_eye decimal(3,1) DEFAULT NULL COMMENT '左眼裸眼视力(5分制)' AFTER exam_id,
    ADD COLUMN right_eye decimal(3,1) DEFAULT NULL COMMENT '右眼裸眼视力(5分制)' AFTER left_eye,
    ADD COLUMN remark varchar(255) DEFAULT NULL COMMENT '备注',
    ADD COLUMN operator_id int DEFAULT NULL COMMENT '录入人ID',
    ADD COLUMN create_time datetime DEFAULT NULL COMMENT '创建时间';
-- 从旧 data JSON 回填左右眼（旧格式如 {"left_eye":"5.0","right_eye":"4.8"}）
UPDATE `result`
   SET left_eye = CAST(JSON_UNQUOTE(JSON_EXTRACT(data, '$.left_eye')) AS DECIMAL(3,1))
 WHERE left_eye IS NULL AND JSON_VALID(data) AND JSON_TYPE(JSON_EXTRACT(data, '$.left_eye')) IS NOT NULL
   AND JSON_UNQUOTE(JSON_EXTRACT(data, '$.left_eye')) REGEXP '^[0-9]+(\\.[0-9]+)?$';
UPDATE `result`
   SET right_eye = CAST(JSON_UNQUOTE(JSON_EXTRACT(data, '$.right_eye')) AS DECIMAL(3,1))
 WHERE right_eye IS NULL AND JSON_VALID(data) AND JSON_TYPE(JSON_EXTRACT(data, '$.right_eye')) IS NOT NULL
   AND JSON_UNQUOTE(JSON_EXTRACT(data, '$.right_eye')) REGEXP '^[0-9]+(\\.[0-9]+)?$';
UPDATE `result` SET create_time = COALESCE(exam_time, NOW()) WHERE create_time IS NULL;
-- data 为扩展指标，允许为空（一期为 NOT NULL，会导致"仅填左右眼"的录入失败）
ALTER TABLE `result` MODIFY COLUMN data text NULL COMMENT '扩展指标JSON（屈光度/眼轴/眼压等，可空）';
ALTER TABLE `result`
    ADD INDEX idx_result_exam_time (exam_id, exam_time),
    ADD INDEX idx_result_time (exam_time);

-- 4) 留言：增加回复状态与回复内容
ALTER TABLE message
    ADD COLUMN status tinyint NOT NULL DEFAULT 0 COMMENT '0待回复 1已回复' AFTER content,
    ADD COLUMN reply varchar(500) DEFAULT NULL COMMENT '管理员回复',
    ADD COLUMN reply_time datetime DEFAULT NULL COMMENT '回复时间';
ALTER TABLE message ADD INDEX idx_msg_user_time (user_id, create_time), ADD INDEX idx_msg_status (status);

-- 5) 问卷独立表（不再复用 result）
CREATE TABLE IF NOT EXISTS survey (
  id int NOT NULL AUTO_INCREMENT COMMENT '问卷ID',
  user_id int NOT NULL COMMENT '用户ID',
  device_hours double DEFAULT NULL COMMENT '每日电子设备使用时长(小时)',
  wear_glasses tinyint NOT NULL DEFAULT 0 COMMENT '是否戴眼镜 0否1是',
  regular_check tinyint NOT NULL DEFAULT 0 COMMENT '是否定期检查 0否1是',
  late_night tinyint NOT NULL DEFAULT 0 COMMENT '是否熬夜使用设备 0否1是',
  remark varchar(255) DEFAULT NULL COMMENT '补充说明',
  create_time datetime DEFAULT NULL COMMENT '提交时间',
  PRIMARY KEY (id),
  KEY idx_survey_user (user_id, create_time),
  CONSTRAINT survey_ibfk_1 FOREIGN KEY (user_id) REFERENCES `user` (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='视力健康调查问卷';

-- 6) 检查项目补全：补齐 id=9，id=10 由"问卷调查"改为"双眼视觉综合评估"（问卷已独立）
INSERT INTO exam (id, name, description) VALUES
(9, '角膜曲率检查', '通过角膜曲率计测量角膜前表面曲率半径，评估散光来源与角膜形态，是角膜塑形镜验配和屈光发育评估的重要依据。'),
(10, '双眼视觉综合评估', '综合评估双眼协调、调节灵敏度与立体视功能，判断是否存在集合不足、调节滞后等双眼视功能异常。')
ON DUPLICATE KEY UPDATE name = VALUES(name), description = VALUES(description);
