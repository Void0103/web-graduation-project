-- ============================================
-- 垃圾分类考试系统 - 完整数据库初始化脚本
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `garbage_exam` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `garbage_exam`;

-- ============================================
-- 第一部分：创建表结构
-- ============================================

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `username` VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
  `password` VARCHAR(255) NOT NULL COMMENT '加密密码',
  `real_name` VARCHAR(50) COMMENT '真实姓名',
  `email` VARCHAR(100) UNIQUE COMMENT '邮箱',
  `phone` VARCHAR(20) COMMENT '手机号',
  `avatar` VARCHAR(500) COMMENT '头像',
  `role` ENUM('ADMIN', 'USER') DEFAULT 'USER' COMMENT '角色',
  `status` TINYINT DEFAULT 1 COMMENT '状态(0禁用,1启用)',
  `last_login_time` DATETIME COMMENT '最后登录时间',
  `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_username(`username`),
  INDEX idx_email(`email`)
) COMMENT='用户表';

-- 题目表（支持单选题、多选题、判断题）
CREATE TABLE IF NOT EXISTS `question` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `content` TEXT NOT NULL COMMENT '题目内容',
  `type` ENUM('SINGLE_CHOICE', 'MULTIPLE_CHOICE', 'JUDGMENT') NOT NULL COMMENT '题型',
  `options` JSON COMMENT '选项(JSON格式)',
  `answer` VARCHAR(500) NOT NULL COMMENT '正确答案',
  `analysis` TEXT COMMENT '答案解析',
  `difficulty` TINYINT DEFAULT 1 COMMENT '难度(1-5)',
  `image_url` VARCHAR(500) COMMENT '图片URL',
  `sort` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT DEFAULT 1 COMMENT '状态(0禁用,1启用)',
  `creator_id` BIGINT COMMENT '创建人',
  `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_difficulty(`difficulty`),
  INDEX idx_type(`type`),
  INDEX idx_status(`status`),
  INDEX idx_type_status(`type`, `status`),
  INDEX idx_creator(`creator_id`)
) COMMENT='题目表';

-- 如果表已存在，更新type列的ENUM定义以支持多选题
ALTER TABLE `question` 
MODIFY COLUMN `type` ENUM('SINGLE_CHOICE', 'MULTIPLE_CHOICE', 'JUDGMENT') NOT NULL COMMENT '题型';

-- 试卷表
CREATE TABLE IF NOT EXISTS `exam_paper` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `title` VARCHAR(200) NOT NULL COMMENT '试卷标题',
  `description` TEXT COMMENT '试卷描述',
  `total_score` INT DEFAULT 100 COMMENT '总分',
  `pass_score` INT DEFAULT 60 COMMENT '及格分数',
  `duration` INT NOT NULL COMMENT '考试时长(分钟)',
  `question_count` INT NOT NULL COMMENT '题目数量',
  `status` TINYINT DEFAULT 0 COMMENT '状态(0草稿,1发布)',
  `creator_id` BIGINT COMMENT '创建人',
  `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_status(`status`),
  INDEX idx_creator(`creator_id`),
  INDEX idx_status_creator(`status`, `creator_id`)
) COMMENT='试卷表';

-- 试卷题目关联表
CREATE TABLE IF NOT EXISTS `exam_paper_question` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `paper_id` BIGINT NOT NULL COMMENT '试卷ID',
  `question_id` BIGINT NOT NULL COMMENT '题目ID',
  `score` INT DEFAULT 5 COMMENT '题目分数',
  `sort` INT DEFAULT 0 COMMENT '排序',
  UNIQUE KEY uk_paper_question(`paper_id`, `question_id`),
  INDEX idx_paper(`paper_id`),
  INDEX idx_question(`question_id`),
  INDEX idx_paper_sort(`paper_id`, `sort`),
  FOREIGN KEY (`paper_id`) REFERENCES `exam_paper`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`question_id`) REFERENCES `question`(`id`) ON DELETE CASCADE
) COMMENT='试卷题目关联表';

-- 考试记录表
CREATE TABLE IF NOT EXISTS `exam_record` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '考生ID',
  `paper_id` BIGINT NOT NULL COMMENT '试卷ID',
  `start_time` DATETIME NOT NULL COMMENT '开始时间',
  `end_time` DATETIME COMMENT '结束时间',
  `submit_time` DATETIME COMMENT '提交时间',
  `total_score` INT COMMENT '总得分',
  `status` TINYINT DEFAULT 0 COMMENT '状态(0进行中,1已完成)',
  `ip_address` VARCHAR(50) COMMENT 'IP地址',
  `device_info` VARCHAR(200) COMMENT '设备信息',
  `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_user(`user_id`),
  INDEX idx_paper(`paper_id`),
  INDEX idx_status(`status`),
  INDEX idx_user_status(`user_id`, `status`),
  INDEX idx_user_paper_status(`user_id`, `paper_id`, `status`),
  INDEX idx_created_time(`created_time`),
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`paper_id`) REFERENCES `exam_paper`(`id`) ON DELETE RESTRICT
) COMMENT='考试记录表';

-- 考试答案表
CREATE TABLE IF NOT EXISTS `exam_answer` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `record_id` BIGINT NOT NULL COMMENT '考试记录ID',
  `question_id` BIGINT NOT NULL COMMENT '题目ID',
  `user_answer` VARCHAR(500) COMMENT '用户答案',
  `is_correct` TINYINT COMMENT '是否正确(0错误,1正确)',
  `score` INT COMMENT '得分',
  `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_record_question(`record_id`, `question_id`),
  INDEX idx_record(`record_id`),
  INDEX idx_question(`question_id`),
  INDEX idx_record_question(`record_id`, `question_id`),
  FOREIGN KEY (`record_id`) REFERENCES `exam_record`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`question_id`) REFERENCES `question`(`id`) ON DELETE CASCADE
) COMMENT='考试答案表';

-- 错题本表
CREATE TABLE IF NOT EXISTS `wrong_question` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `question_id` BIGINT NOT NULL COMMENT '题目ID',
  `wrong_count` INT DEFAULT 1 COMMENT '错误次数',
  `last_wrong_time` DATETIME COMMENT '最后错误时间',
  `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_question(`user_id`, `question_id`),
  INDEX idx_user(`user_id`),
  INDEX idx_question(`question_id`),
  INDEX idx_user_last_time(`user_id`, `last_wrong_time`),
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`question_id`) REFERENCES `question`(`id`) ON DELETE CASCADE
) COMMENT='错题本表';

-- 系统配置表
CREATE TABLE IF NOT EXISTS `system_config` (
  `id` INT PRIMARY KEY AUTO_INCREMENT,
  `config_key` VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
  `config_value` TEXT COMMENT '配置值',
  `description` VARCHAR(200) COMMENT '描述',
  `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT='系统配置表';

-- ============================================
-- 第二部分：初始化测试数据
-- ============================================

-- 用户数据（密码使用BCrypt加密，默认密码：123456）
-- 密码哈希值：$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW (对应密码: 123456)
INSERT INTO `user` (`id`, `username`, `password`, `real_name`, `email`, `phone`, `role`, `status`, `created_time`, `updated_time`) VALUES 
(1, 'admin', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', '系统管理员', 'admin@example.com', '13800138000', 'ADMIN', 1, NOW(), NOW()),
(2, 'user1', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', '张三', 'zhangsan@example.com', '13900139000', 'USER', 1, NOW(), NOW())
ON DUPLICATE KEY UPDATE `password` = VALUES(`password`);

-- ============================================
-- 第三部分：题目数据
-- ============================================

-- 单选题（10道）
INSERT INTO `question` (`id`, `content`, `type`, `options`, `answer`, `analysis`, `difficulty`, `sort`, `status`, `creator_id`, `created_time`, `updated_time`) VALUES 
(1, '以下哪个物品属于可回收垃圾？', 'SINGLE_CHOICE', 
 '{"A": "废电池", "B": "旧报纸", "C": "剩菜剩饭", "D": "用过的纸巾"}', 
 'B', '旧报纸属于可回收垃圾，废电池是有害垃圾，剩菜剩饭是厨余垃圾，用过的纸巾是其他垃圾。', 
 1, 1, 1, 1, NOW(), NOW()),

(3, '以下哪些属于可回收垃圾？', 'SINGLE_CHOICE',
 '{"A": "塑料瓶", "B": "废电池", "C": "剩菜剩饭", "D": "用过的纸巾"}',
 'A', '塑料瓶属于可回收垃圾，可以回收再利用。废电池是有害垃圾，剩菜剩饭是厨余垃圾，用过的纸巾是其他垃圾。',
 1, 3, 1, 1, NOW(), NOW()),

(4, '废电池应该投放到哪个垃圾桶？', 'SINGLE_CHOICE',
 '{"A": "可回收垃圾", "B": "有害垃圾", "C": "厨余垃圾", "D": "其他垃圾"}',
 'B', '废电池含有重金属等有害物质，会对环境和人体健康造成危害，属于有害垃圾。',
 2, 4, 1, 1, NOW(), NOW()),

(7, '以下哪个不属于可回收垃圾？', 'SINGLE_CHOICE',
 '{"A": "玻璃瓶", "B": "金属罐", "C": "用过的纸巾", "D": "旧衣服"}',
 'C', '用过的纸巾因为被污染，无法回收，属于其他垃圾。玻璃瓶、金属罐、旧衣服都属于可回收垃圾。',
 2, 7, 1, 1, NOW(), NOW()),

(10, '以下哪个属于可回收垃圾？', 'SINGLE_CHOICE',
 '{"A": "废电池", "B": "剩菜剩饭", "C": "旧报纸", "D": "用过的纸巾"}',
 'C', '旧报纸属于可回收垃圾，可以回收再利用。废电池是有害垃圾，剩菜剩饭是厨余垃圾，用过的纸巾是其他垃圾。',
 1, 10, 1, 1, NOW(), NOW())

ON DUPLICATE KEY UPDATE `content` = VALUES(`content`), `options` = VALUES(`options`), `answer` = VALUES(`answer`);

-- 判断题（10道，使用"正确"/"错误"格式）
INSERT INTO `question` (`id`, `content`, `type`, `options`, `answer`, `analysis`, `difficulty`, `sort`, `status`, `creator_id`, `created_time`, `updated_time`) VALUES 
(2, '过期药品属于有害垃圾吗？', 'JUDGMENT', 
 NULL, 
 '正确', '过期药品含有有害化学成分，会对环境和人体健康造成危害，属于有害垃圾。', 
 2, 2, 1, 1, NOW(), NOW()),

(5, '剩菜剩饭属于厨余垃圾。', 'JUDGMENT',
 NULL,
 '正确', '剩菜剩饭属于厨余垃圾，可以通过生物技术处理变成肥料。',
 1, 5, 1, 1, NOW(), NOW()),

(6, '用过的纸巾属于其他垃圾。', 'JUDGMENT',
 NULL,
 '正确', '用过的纸巾因为被污染，无法回收，属于其他垃圾。',
 1, 6, 1, 1, NOW(), NOW()),

(8, '过期药品属于有害垃圾。', 'JUDGMENT',
 NULL,
 '正确', '过期药品含有有害化学成分，会对环境和人体健康造成危害，属于有害垃圾。',
 2, 8, 1, 1, NOW(), NOW()),

(9, '果皮属于厨余垃圾。', 'JUDGMENT',
 NULL,
 '正确', '果皮属于厨余垃圾，可以通过生物技术处理变成肥料。',
 1, 9, 1, 1, NOW(), NOW()),

(16, '玻璃瓶属于可回收垃圾。', 'JUDGMENT', NULL, '正确', '玻璃瓶属于可回收垃圾，可以回收再利用。', 1, 16, 1, 1, NOW(), NOW()),

(17, '废电池可以投放到可回收垃圾桶。', 'JUDGMENT', NULL, '错误', '废电池含有重金属等有害物质，属于有害垃圾，不能投放到可回收垃圾桶。', 2, 17, 1, 1, NOW(), NOW()),

(18, '剩菜剩饭可以通过生物技术处理变成肥料。', 'JUDGMENT', NULL, '正确', '剩菜剩饭属于厨余垃圾，可以通过生物技术处理变成肥料。', 1, 18, 1, 1, NOW(), NOW()),

(19, '用过的纸巾可以回收再利用。', 'JUDGMENT', NULL, '错误', '用过的纸巾因为被污染，无法回收，属于其他垃圾。', 1, 19, 1, 1, NOW(), NOW()),

(20, '金属罐属于可回收垃圾。', 'JUDGMENT', NULL, '正确', '金属罐属于可回收垃圾，可以回收再利用。', 1, 20, 1, 1, NOW(), NOW())

ON DUPLICATE KEY UPDATE `content` = VALUES(`content`), `answer` = VALUES(`answer`);

-- 多选题（10道）
INSERT INTO `question` (`id`, `content`, `type`, `options`, `answer`, `analysis`, `difficulty`, `sort`, `status`, `creator_id`, `created_time`, `updated_time`) VALUES 
(11, '以下哪些物品属于可回收垃圾？（多选）', 'MULTIPLE_CHOICE', 
 '{"A": "旧报纸", "B": "塑料瓶", "C": "金属罐", "D": "玻璃瓶"}', 
 'A,B,C,D', '旧报纸、塑料瓶、金属罐、玻璃瓶都属于可回收垃圾，可以回收再利用。', 
 2, 11, 1, 1, NOW(), NOW()),

(12, '以下哪些属于可回收垃圾？（多选）', 'MULTIPLE_CHOICE',
 '{"A": "旧衣服", "B": "废电池", "C": "纸箱", "D": "用过的纸巾"}',
 'A,C', '旧衣服和纸箱属于可回收垃圾。废电池是有害垃圾，用过的纸巾是其他垃圾。',
 2, 12, 1, 1, NOW(), NOW()),

(13, '以下哪些属于有害垃圾？（多选）', 'MULTIPLE_CHOICE',
 '{"A": "废电池", "B": "过期药品", "C": "荧光灯管", "D": "剩菜剩饭"}',
 'A,B,C', '废电池、过期药品、荧光灯管都属于有害垃圾，含有有害物质。剩菜剩饭是厨余垃圾。',
 2, 13, 1, 1, NOW(), NOW()),

(14, '以下哪些属于厨余垃圾？（多选）', 'MULTIPLE_CHOICE',
 '{"A": "剩菜剩饭", "B": "果皮", "C": "茶叶渣", "D": "塑料包装"}',
 'A,B,C', '剩菜剩饭、果皮、茶叶渣都属于厨余垃圾，可以通过生物技术处理。塑料包装是可回收垃圾。',
 2, 14, 1, 1, NOW(), NOW()),

(15, '以下哪些属于其他垃圾？（多选）', 'MULTIPLE_CHOICE',
 '{"A": "用过的纸巾", "B": "烟头", "C": "一次性餐具", "D": "旧报纸"}',
 'A,B,C', '用过的纸巾、烟头、一次性餐具都属于其他垃圾。旧报纸是可回收垃圾。',
 2, 15, 1, 1, NOW(), NOW()),

(21, '以下哪些物品可以回收再利用？（多选）', 'MULTIPLE_CHOICE',
 '{"A": "易拉罐", "B": "旧书", "C": "塑料袋", "D": "废电池"}',
 'A,B,C', '易拉罐、旧书、塑料袋都可以回收再利用。废电池是有害垃圾，需要特殊处理。',
 2, 21, 1, 1, NOW(), NOW()),

(22, '以下哪些物品含有有害物质？（多选）', 'MULTIPLE_CHOICE',
 '{"A": "水银温度计", "B": "油漆桶", "C": "过期化妆品", "D": "果皮"}',
 'A,B,C', '水银温度计、油漆桶、过期化妆品都含有有害物质，属于有害垃圾。果皮是厨余垃圾。',
 2, 22, 1, 1, NOW(), NOW()),

(23, '以下哪些可以制作成肥料？（多选）', 'MULTIPLE_CHOICE',
 '{"A": "菜叶", "B": "骨头", "C": "蛋壳", "D": "塑料瓶"}',
 'A,B,C', '菜叶、骨头、蛋壳都属于厨余垃圾，可以通过生物技术处理变成肥料。塑料瓶是可回收垃圾。',
 2, 23, 1, 1, NOW(), NOW()),

(24, '以下哪些属于其他垃圾？（多选）', 'MULTIPLE_CHOICE',
 '{"A": "破损的陶瓷", "B": "一次性纸杯", "C": "卫生纸", "D": "金属罐"}',
 'A,B,C', '破损的陶瓷、一次性纸杯、卫生纸都属于其他垃圾。金属罐是可回收垃圾。',
 2, 24, 1, 1, NOW(), NOW()),

(25, '以下哪些属于可回收垃圾？（多选）', 'MULTIPLE_CHOICE',
 '{"A": "纸盒", "B": "易拉罐", "C": "玻璃瓶", "D": "剩菜剩饭"}',
 'A,B,C', '纸盒、易拉罐、玻璃瓶都属于可回收垃圾。剩菜剩饭是厨余垃圾。',
 2, 25, 1, 1, NOW(), NOW())

ON DUPLICATE KEY UPDATE `content` = VALUES(`content`), `options` = VALUES(`options`), `answer` = VALUES(`answer`);

-- ============================================
-- 第四部分：试卷数据
-- ============================================

-- 创建测试试卷（包含所有题型）
-- 试卷1：5道单选题(10分) + 3道多选题(15分) + 2道判断题(5分) = 105分
-- 试卷2：5道单选题(5分) + 5道多选题(8分) + 5道判断题(5分) = 90分
INSERT INTO `exam_paper` (`id`, `title`, `description`, `total_score`, `pass_score`, `duration`, `question_count`, `status`, `creator_id`, `created_time`, `updated_time`) VALUES 
(1, '垃圾分类基础知识测试', '本试卷包含单选题、多选题和判断题，全面测试垃圾分类基础知识。', 105, 63, 30, 10, 1, 1, NOW(), NOW()),
(2, '垃圾分类进阶测试', '难度较高的垃圾分类测试，包含更多综合题目。', 90, 54, 45, 15, 1, 1, NOW(), NOW())

ON DUPLICATE KEY UPDATE `title` = VALUES(`title`), `description` = VALUES(`description`);

-- 试卷1的题目（10道题：5道单选题，3道多选题，2道判断题）
INSERT INTO `exam_paper_question` (`paper_id`, `question_id`, `score`, `sort`) VALUES 
-- 单选题
(1, 1, 10, 1),
(1, 3, 10, 2),
(1, 4, 10, 3),
(1, 7, 10, 4),
(1, 10, 10, 5),
-- 多选题
(1, 11, 15, 6),
(1, 12, 15, 7),
(1, 13, 15, 8),
-- 判断题
(1, 2, 5, 9),
(1, 5, 5, 10)

ON DUPLICATE KEY UPDATE `score` = VALUES(`score`), `sort` = VALUES(`sort`);

-- 试卷2的题目（15道题：5道单选题，5道多选题，5道判断题）
INSERT INTO `exam_paper_question` (`paper_id`, `question_id`, `score`, `sort`) VALUES 
-- 单选题
(2, 1, 5, 1),
(2, 3, 5, 2),
(2, 4, 5, 3),
(2, 7, 5, 4),
(2, 10, 5, 5),
-- 多选题
(2, 11, 8, 6),
(2, 12, 8, 7),
(2, 13, 8, 8),
(2, 14, 8, 9),
(2, 15, 8, 10),
-- 判断题
(2, 2, 5, 11),
(2, 5, 5, 12),
(2, 6, 5, 13),
(2, 8, 5, 14),
(2, 9, 5, 15)

ON DUPLICATE KEY UPDATE `score` = VALUES(`score`), `sort` = VALUES(`sort`);

-- ============================================
-- 完成
-- ============================================
SELECT '数据库初始化完成！' AS message;

