-- =====================================================
-- eyecare 数据库初始化脚本 (青少年视力调查系统)
-- 用法:  mysql -uroot -p -e "source E:/QQData/eyecare-server/db/init.sql"
-- 说明: 账号不在此脚本创建, 请通过注册接口 /user/register 自行注册
--       密码由 BCrypt 加密存储 (见 UserController)
-- =====================================================
CREATE DATABASE IF NOT EXISTS eyecare DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE eyecare;

-- 用户表
CREATE TABLE IF NOT EXISTS user (
  id int NOT NULL AUTO_INCREMENT COMMENT '用户ID，主键，自增',
  username varchar(255) NOT NULL COMMENT '用户名，唯一索引',
  password varchar(255) NOT NULL COMMENT '密码，BCrypt加密存储',
  name varchar(255) DEFAULT NULL COMMENT '用户真实姓名',
  gender char(1) DEFAULT NULL COMMENT '性别',
  age int DEFAULT NULL COMMENT '年龄',
  phone varchar(255) DEFAULT NULL COMMENT '电话号码',
  email varchar(255) DEFAULT NULL COMMENT '电子邮箱',
  register_time datetime DEFAULT NULL COMMENT '注册时间',
  token varchar(255) DEFAULT NULL COMMENT '旧版加密盐(已废弃)',
  PRIMARY KEY (id),
  UNIQUE KEY username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';

-- 检查项目表 (删除会级联删除其预约与结果)
CREATE TABLE IF NOT EXISTS exam (
  id int NOT NULL AUTO_INCREMENT COMMENT '检测项目ID，主键，自增',
  name varchar(255) NOT NULL COMMENT '检测项目名称',
  description text COMMENT '检测项目描述',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='检查项目表';

-- 预约表 (id 降序主键, 与原库一致)
CREATE TABLE IF NOT EXISTS appointment (
  id int NOT NULL AUTO_INCREMENT COMMENT '预约ID，主键，自增',
  user_id int NOT NULL COMMENT '用户ID，外键关联用户表',
  exam_id int NOT NULL COMMENT '检测项目ID，外键关联检测项目表',
  appointment_time datetime NOT NULL COMMENT '预约时间',
  status int NOT NULL DEFAULT 0 COMMENT '预约状态 0待确认/1已确认/2已取消',
  PRIMARY KEY (id DESC) USING BTREE,
  KEY user_id (user_id),
  KEY exam_id (exam_id),
  appointment_ibfk_1 FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
  appointment_ibfk_2 FOREIGN KEY (exam_id) REFERENCES exam(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='预约表';

-- 检测结果表
CREATE TABLE IF NOT EXISTS result (
  id int NOT NULL AUTO_INCREMENT COMMENT '检测结果ID，主键，自增',
  appointment_id int NOT NULL COMMENT '预约ID，外键关联预约表',
  exam_id int NOT NULL COMMENT '检测项目ID，外键关联检测项目表',
  data text NOT NULL COMMENT '检测结果数据，JSON格式，如 {"left_eye":"5.0","right_eye":"4.8"}',
  exam_time datetime NOT NULL COMMENT '检测时间',
  PRIMARY KEY (id),
  KEY appointment_id (appointment_id),
  KEY exam_id (exam_id),
  result_ibfk_1 FOREIGN KEY (appointment_id) REFERENCES appointment(id) ON DELETE CASCADE,
  result_ibfk_2 FOREIGN KEY (exam_id) REFERENCES exam(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='检测结果表';

-- 留言表
CREATE TABLE IF NOT EXISTS message (
  id int NOT NULL AUTO_INCREMENT COMMENT '留言ID，主键，自增',
  user_id int NOT NULL COMMENT '用户ID，外键关联用户表',
  content text NOT NULL COMMENT '留言内容',
  create_time datetime NOT NULL COMMENT '留言时间',
  PRIMARY KEY (id),
  KEY user_id (user_id),
  message_ibfk_1 FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='留言表';

-- 初始化检查项目 (10项)
INSERT INTO exam (id, name, description) VALUES
(1, '裸眼视力检查', '在不佩戴任何矫正眼镜的情况下测量视力，通常使用E字视力表（五分制或小数记录法）。例如，8岁以上儿童裸眼视力应达到5.0（1.0），低于此值可能提示视力异常'),
(2, '屈光度检查', '项目细分：球镜（DS）：表示近视（负值，如-1.25D为125度近视）或远视（正值，如+2.00D为200度远视）。柱镜（DC）：表示散光度数（如-1.50D为150度散光），需结合轴位（散光方向）综合评估。等效球镜（SE）：综合球镜和柱镜的数值，用于评估远视储备。检测方法：通常通过电脑验光仪或综合验光仪完成'),
(3, '散瞳验光', '使用睫状肌麻痹药物（如阿托品）消除眼睛调节功能的影响，获得准确的屈光状态。是诊断真性近视的“金标准”。适用人群：16岁以下初次验光或复查的青少年，尤其是怀疑假性近视者。意义：区分真性与假性近视，避免误配眼镜导致度数加深'),
(4, '眼轴长度测量', '通过光学生物测量仪检测眼球的轴向长度，结合角膜曲率评估近视发展趋势。意义：眼轴过长是近视发展的关键指标，正常儿童眼轴随年龄增长逐渐延长，过快增长需警惕近视风险'),
(5, '眼压检查', '测量眼内压力，筛查青光眼等潜在疾病。儿童长时间近距离用眼可能导致眼压异常。方法：非接触式眼压计或Goldmann压平式眼压计'),
(6, '视功能检查', '调节功能：评估眼睛调节能力，如调节幅度和灵敏度。融合与立体视：测试双眼协同工作和立体视觉能力。眼位检查：判断是否存在斜视或隐斜视，影响配镜处方'),
(7, '裂隙灯与眼底检查', '裂隙灯检查：观察眼睑、角膜、结膜等前节结构，排除炎症或器质性病变。眼底检查：通过检眼镜观察视网膜、视神经等，筛查高度近视可能引发的豹纹状眼底、视网膜脱离等病变'),
(8, '远视储备评估', '通过散瞳验光后的等效球镜值判断生理性远视储备量（如6岁儿童应有约+1.50D远视）。意义：远视储备过早消耗（如低于同龄标准）提示近视高风险，需加强防控'),
(10, '问卷调查', '第一次青少年视力调查')
ON DUPLICATE KEY UPDATE name=VALUES(name), description=VALUES(description);
