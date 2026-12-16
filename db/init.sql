-- ============================================================
-- eyecare 数据库初始化脚本（V2 企业级结构，全新部署用）
-- 用法: mysql -uroot -p --default-character-set=utf8mb4 < db/init.sql
-- 已有旧库升级请执行 db/migrate-v2.sql
-- 默认管理员: admin / 123456 （首次登录后请立即修改）
-- 密码使用 BCrypt 存储（每次 encode 自动加盐，不可逆）
-- ============================================================
CREATE DATABASE IF NOT EXISTS eyecare DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE eyecare;

-- ---------------- 用户表 ----------------
CREATE TABLE IF NOT EXISTS `user` (
  id int NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  username varchar(255) NOT NULL COMMENT '用户名（唯一）',
  password varchar(255) NOT NULL COMMENT '密码（BCrypt）',
  name varchar(255) DEFAULT NULL COMMENT '真实姓名',
  gender char(1) DEFAULT NULL COMMENT '性别',
  age int DEFAULT NULL COMMENT '年龄',
  phone varchar(255) DEFAULT NULL COMMENT '手机号',
  email varchar(255) DEFAULT NULL COMMENT '邮箱',
  role varchar(16) NOT NULL DEFAULT 'USER' COMMENT '角色 USER/ADMIN',
  register_time datetime DEFAULT NULL COMMENT '注册时间',
  token varchar(255) DEFAULT NULL COMMENT '旧版加密盐（已废弃，仅兼容历史数据）',
  PRIMARY KEY (id),
  UNIQUE KEY username (username),
  KEY idx_user_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';

-- ---------------- 检查项目表 ----------------
CREATE TABLE IF NOT EXISTS exam (
  id int NOT NULL AUTO_INCREMENT COMMENT '检查项目ID',
  name varchar(255) NOT NULL COMMENT '项目名称',
  description text COMMENT '项目说明',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='检查项目表';

-- ---------------- 预约表 ----------------
-- status: 0待确认 1已确认 2已完成 3已取消
CREATE TABLE IF NOT EXISTS appointment (
  id int NOT NULL AUTO_INCREMENT COMMENT '预约ID',
  user_id int NOT NULL COMMENT '用户ID',
  exam_id int NOT NULL COMMENT '检查项目ID',
  appointment_time datetime NOT NULL COMMENT '预约日期',
  status int NOT NULL DEFAULT 0 COMMENT '0待确认 1已确认 2已完成 3已取消',
  remark varchar(255) DEFAULT NULL COMMENT '用户备注',
  create_time datetime DEFAULT NULL COMMENT '创建时间',
  update_time datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id DESC) USING BTREE,
  KEY user_id (user_id),
  KEY exam_id (exam_id),
  KEY idx_app_user_time (user_id, appointment_time),
  KEY idx_app_status (status),
  CONSTRAINT appointment_ibfk_1 FOREIGN KEY (user_id) REFERENCES `user` (id) ON DELETE CASCADE,
  CONSTRAINT appointment_ibfk_2 FOREIGN KEY (exam_id) REFERENCES exam (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='预约表';

-- ---------------- 检测结果表 ----------------
CREATE TABLE IF NOT EXISTS `result` (
  id int NOT NULL AUTO_INCREMENT COMMENT '结果ID',
  appointment_id int NOT NULL COMMENT '预约ID',
  exam_id int NOT NULL COMMENT '检查项目ID',
  left_eye decimal(3,1) DEFAULT NULL COMMENT '左眼裸眼视力(5分制)',
  right_eye decimal(3,1) DEFAULT NULL COMMENT '右眼裸眼视力(5分制)',
  data text NULL COMMENT '扩展指标JSON（屈光度/眼轴/眼压等）',
  remark varchar(255) DEFAULT NULL COMMENT '备注',
  operator_id int DEFAULT NULL COMMENT '录入人ID',
  exam_time datetime NOT NULL COMMENT '检测时间',
  create_time datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (id),
  KEY appointment_id (appointment_id),
  KEY exam_id (exam_id),
  KEY idx_result_exam_time (exam_id, exam_time),
  KEY idx_result_time (exam_time),
  CONSTRAINT result_ibfk_1 FOREIGN KEY (appointment_id) REFERENCES appointment (id) ON DELETE CASCADE,
  CONSTRAINT result_ibfk_2 FOREIGN KEY (exam_id) REFERENCES exam (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='检测结果表';

-- ---------------- 留言表 ----------------
CREATE TABLE IF NOT EXISTS message (
  id int NOT NULL AUTO_INCREMENT COMMENT '留言ID',
  user_id int NOT NULL COMMENT '用户ID',
  content text NOT NULL COMMENT '留言内容',
  status tinyint NOT NULL DEFAULT 0 COMMENT '0待回复 1已回复',
  create_time datetime NOT NULL COMMENT '留言时间',
  reply varchar(500) DEFAULT NULL COMMENT '管理员回复',
  reply_time datetime DEFAULT NULL COMMENT '回复时间',
  PRIMARY KEY (id),
  KEY user_id (user_id),
  KEY idx_msg_user_time (user_id, create_time),
  KEY idx_msg_status (status),
  CONSTRAINT message_ibfk_1 FOREIGN KEY (user_id) REFERENCES `user` (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='留言表';

-- ---------------- 视力健康问卷表 ----------------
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

-- ---------------- 初始化数据 ----------------
-- 默认管理员 admin / 123456（BCrypt）
INSERT INTO `user` (username, password, name, role, register_time)
VALUES ('admin', '$2a$10$I4fJTLc98JHjuimS7Pj48O2PYkF3MHWWBIvINylH0mmbA32uz.2Aa', '系统管理员', 'ADMIN', NOW())
ON DUPLICATE KEY UPDATE role = 'ADMIN';

-- 检查项目（10 项）
INSERT INTO exam (id, name, description) VALUES
(1, '裸眼视力检查', '在不佩戴任何矫正眼镜的情况下测量视力，通常使用E字视力表（五分制或小数记录法）。例如，8岁以上儿童裸眼视力应达到5.0（1.0），低于此值可能提示视力异常'),
(2, '屈光度检查', '项目细分：球镜（DS）：表示近视（负值，如-1.25D为125度近视）或远视（正值，如+2.00D为200度远视）。柱镜（DC）：表示散光度数（如-1.50D为150度散光），需结合轴位（散光方向）综合评估。等效球镜（SE）：综合球镜和柱镜的数值，用于评估远视储备。检测方法：通常通过电脑验光仪或综合验光仪完成'),
(3, '散瞳验光', '使用睫状肌麻痹药物（如阿托品）消除眼睛调节功能的影响，获得准确的屈光状态。是诊断真性近视的“金标准”。适用人群：16岁以下初次验光或复查的青少年，尤其是怀疑假性近视者。意义：区分真性与假性近视，避免误配眼镜导致度数加深'),
(4, '眼轴长度测量', '通过光学生物测量仪检测眼球的轴向长度，结合角膜曲率评估近视发展趋势。意义：眼轴过长是近视发展的关键指标，正常儿童眼轴随年龄增长逐渐延长，过快增长需警惕近视风险'),
(5, '眼压检查', '测量眼内压力，筛查青光眼等潜在疾病。儿童长时间近距离用眼可能导致眼压异常。方法：非接触式眼压计或Goldmann压平式眼压计'),
(6, '视功能检查', '调节功能：评估眼睛调节能力，如调节幅度和灵敏度。融合与立体视：测试双眼协同工作和立体视觉能力。眼位检查：判断是否存在斜视或隐斜视，影响配镜处方'),
(7, '裂隙灯与眼底检查', '裂隙灯检查：观察眼睑、角膜、结膜等前节结构，排除炎症或器质性病变。眼底检查：通过检眼镜观察视网膜、视神经等，筛查高度近视可能引发的豹纹状眼底、视网膜脱离等病变'),
(8, '远视储备评估', '通过散瞳验光后的等效球镜值判断生理性远视储备量（如6岁儿童应有约+1.50D远视）。意义：远视储备过早消耗（如低于同龄标准）提示近视高风险，需加强防控'),
(9, '角膜曲率检查', '通过角膜曲率计测量角膜前表面曲率半径，评估散光来源与角膜形态，是角膜塑形镜验配和屈光发育评估的重要依据'),
(10, '双眼视觉综合评估', '综合评估双眼协调、调节灵敏度与立体视功能，判断是否存在集合不足、调节滞后等双眼视功能异常')
ON DUPLICATE KEY UPDATE name = VALUES(name), description = VALUES(description);
