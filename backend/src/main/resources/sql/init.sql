-- MySQL 容器会通过 MYSQL_DATABASE 环境变量自动创建数据库并设置为当前数据库
-- 此处无需重复创建，直接使用即可
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- Table structure for category
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `parent_id` BIGINT DEFAULT NULL COMMENT '父分类ID',
  `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '描述',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_parent` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书分类表';

-- Table structure for author
DROP TABLE IF EXISTS `author`;
CREATE TABLE `author` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '作者ID',
  `name` VARCHAR(50) NOT NULL COMMENT '作者姓名',
  `nationality` VARCHAR(50) DEFAULT NULL COMMENT '国籍',
  `biography` TEXT DEFAULT NULL COMMENT '作者简介',
  `birth_date` DATETIME DEFAULT NULL COMMENT '出生日期',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='作者信息表';

-- Table structure for book
DROP TABLE IF EXISTS `book`;
CREATE TABLE `book` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '图书ID',
  `isbn` VARCHAR(20) NOT NULL COMMENT 'ISBN号',
  `barcode` VARCHAR(50) DEFAULT NULL COMMENT '图书条码',
  `title` VARCHAR(100) NOT NULL COMMENT '书名',
  `author` VARCHAR(50) NOT NULL COMMENT '作者',
  `category_id` BIGINT NOT NULL COMMENT '分类ID',
  `publisher` VARCHAR(100) DEFAULT NULL COMMENT '出版社',
  `publish_date` DATE DEFAULT NULL COMMENT '出版日期',
  `stock` INT NOT NULL DEFAULT 0 COMMENT '库存数量',
  `description` TEXT DEFAULT NULL COMMENT '书籍简介',
  `cover_url` VARCHAR(255) DEFAULT NULL COMMENT '封面图URL',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_isbn` (`isbn`),
  UNIQUE KEY `uk_barcode` (`barcode`),
  KEY `idx_category` (`category_id`),
  CONSTRAINT `fk_book_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书信息表';

-- Table structure for sys_role
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_code` VARCHAR(50) NOT NULL COMMENT '角色编码',
  `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '描述',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0禁用, 1启用',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- Table structure for sys_permission
DROP TABLE IF EXISTS `sys_permission`;
CREATE TABLE `sys_permission` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '权限ID',
  `permission_code` VARCHAR(100) NOT NULL COMMENT '权限编码',
  `permission_name` VARCHAR(50) NOT NULL COMMENT '权限名称',
  `resource_type` VARCHAR(20) NOT NULL DEFAULT 'MENU' COMMENT '资源类型: MENU菜单, BUTTON按钮, API接口',
  `parent_id` BIGINT DEFAULT NULL COMMENT '父权限ID',
  `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '描述',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_permission_code` (`permission_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='权限表';

-- Table structure for sys_role_permission
DROP TABLE IF EXISTS `sys_role_permission`;
CREATE TABLE `sys_role_permission` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  `permission_id` BIGINT NOT NULL COMMENT '权限ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`),
  KEY `idx_role` (`role_id`),
  KEY `idx_permission` (`permission_id`),
  CONSTRAINT `fk_rp_role` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`),
  CONSTRAINT `fk_rp_permission` FOREIGN KEY (`permission_id`) REFERENCES `sys_permission` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限关联表';

-- Table structure for user_level
DROP TABLE IF EXISTS `user_level`;
CREATE TABLE `user_level` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '等级ID',
  `level_name` VARCHAR(50) NOT NULL COMMENT '等级名称',
  `level_code` VARCHAR(50) NOT NULL COMMENT '等级编码',
  `min_points` INT NOT NULL DEFAULT 0 COMMENT '所需最小积分',
  `max_points` INT NOT NULL DEFAULT 0 COMMENT '所需最大积分',
  `icon_url` VARCHAR(255) DEFAULT NULL COMMENT '等级图标URL',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '等级描述',
  `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_level_code` (`level_code`),
  UNIQUE KEY `uk_min_points` (`min_points`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户等级配置表';

-- Table structure for user
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码',
  `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
  `role` VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色: ADMIN, USER',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '电话',
  `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
  `points` INT NOT NULL DEFAULT 0 COMMENT '当前积分',
  `level_id` BIGINT DEFAULT NULL COMMENT '当前等级ID',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0禁用, 1启用',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_level` (`level_id`),
  CONSTRAINT `fk_user_level` FOREIGN KEY (`level_id`) REFERENCES `user_level` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- Table structure for user_points_log
DROP TABLE IF EXISTS `user_points_log`;
CREATE TABLE `user_points_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `points` INT NOT NULL COMMENT '变动积分(正数增加,负数减少)',
  `type` VARCHAR(50) NOT NULL COMMENT '变动类型: BORROW, RETURN, REVIEW, PUNISH, SYSTEM',
  `source` VARCHAR(255) DEFAULT NULL COMMENT '变动来源描述',
  `related_id` BIGINT DEFAULT NULL COMMENT '关联业务ID',
  `balance` INT NOT NULL COMMENT '变动后余额',
  `operator` VARCHAR(50) DEFAULT NULL COMMENT '操作人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_type` (`type`),
  KEY `idx_create_time` (`create_time`),
  CONSTRAINT `fk_log_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户积分变动记录表';

-- Table structure for sys_user_role
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_role` (`role_id`),
  CONSTRAINT `fk_ur_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  CONSTRAINT `fk_ur_role` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- Table structure for book_comment
DROP TABLE IF EXISTS `comment_like`;
DROP TABLE IF EXISTS `book_comment`;
CREATE TABLE `book_comment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `book_id` BIGINT NOT NULL COMMENT '图书ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `content` VARCHAR(1000) NOT NULL COMMENT '评论内容',
  `rating` TINYINT DEFAULT NULL COMMENT '评分: 1-5星',
  `like_count` INT NOT NULL DEFAULT 0 COMMENT '点赞数',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_book` (`book_id`),
  KEY `idx_user` (`user_id`),
  CONSTRAINT `fk_comment_book` FOREIGN KEY (`book_id`) REFERENCES `book` (`id`),
  CONSTRAINT `fk_comment_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书评论表';

CREATE TABLE `comment_like` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `comment_id` BIGINT NOT NULL COMMENT '评论ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_comment_user` (`comment_id`, `user_id`),
  KEY `idx_comment` (`comment_id`),
  CONSTRAINT `fk_like_comment` FOREIGN KEY (`comment_id`) REFERENCES `book_comment` (`id`),
  CONSTRAINT `fk_like_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论点赞表';

-- Table structure for borrow_record
DROP TABLE IF EXISTS `borrow_record`;
CREATE TABLE `borrow_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `book_id` BIGINT NOT NULL COMMENT '图书ID',
  `borrow_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '借阅时间',
  `return_time` DATETIME DEFAULT NULL COMMENT '归还时间',
  `due_time` DATETIME DEFAULT NULL COMMENT '应还时间',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '借阅状态: 0借阅中, 1已归还, 2逾期',
  `rating` TINYINT DEFAULT NULL COMMENT '评分: 1-5星',
  `review` VARCHAR(500) DEFAULT NULL COMMENT '评价内容',
  `renew_count` INT NOT NULL DEFAULT 0 COMMENT '续借次数',
  `last_renew_time` DATETIME DEFAULT NULL COMMENT '最后续借时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_book` (`book_id`),
  KEY `idx_due_time` (`due_time`),
  CONSTRAINT `fk_record_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  CONSTRAINT `fk_record_book` FOREIGN KEY (`book_id`) REFERENCES `book` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='借阅记录表';

-- Table structure for reservation
DROP TABLE IF EXISTS `reservation`;
CREATE TABLE `reservation` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '预约ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `book_id` BIGINT NOT NULL COMMENT '图书ID',
  `reserve_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '预约时间',
  `expire_time` DATETIME NOT NULL COMMENT '过期时间',
  `borrow_time` DATETIME DEFAULT NULL COMMENT '借阅时间（预约转借阅）',
  `cancel_time` DATETIME DEFAULT NULL COMMENT '取消时间',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '预约状态: 0待借阅, 1已借阅, 2已取消, 3已过期',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_book` (`book_id`),
  KEY `idx_status` (`status`),
  CONSTRAINT `fk_reservation_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  CONSTRAINT `fk_reservation_book` FOREIGN KEY (`book_id`) REFERENCES `book` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书预约记录表';

-- Seed Data
INSERT INTO `sys_role` (`role_code`, `role_name`, `description`) VALUES
('ADMIN', '管理员', '系统管理员，拥有所有权限'),
('USER', '普通用户', '普通用户，拥有基本借阅权限');

INSERT INTO `sys_permission` (`permission_code`, `permission_name`, `resource_type`, `parent_id`, `sort_order`, `description`) VALUES
('book:manage', '图书管理', 'MENU', NULL, 1, '图书管理菜单'),
('book:add', '新增图书', 'BUTTON', 1, 1, '新增图书按钮'),
('book:edit', '编辑图书', 'BUTTON', 1, 2, '编辑图书按钮'),
('book:delete', '删除图书', 'BUTTON', 1, 3, '删除图书按钮'),
('borrow:manage', '借阅管理', 'MENU', NULL, 2, '借阅管理菜单'),
('borrow:record', '借阅记录', 'BUTTON', 5, 1, '查看借阅记录'),
('borrow:return', '归还图书', 'BUTTON', 5, 2, '归还图书操作'),
('user:manage', '用户管理', 'MENU', NULL, 3, '用户管理菜单'),
('user:add', '新增用户', 'BUTTON', 8, 1, '新增用户按钮'),
('user:edit', '编辑用户', 'BUTTON', 8, 2, '编辑用户按钮'),
('user:delete', '删除用户', 'BUTTON', 8, 3, '删除用户按钮'),
('stats:view', '统计分析', 'MENU', NULL, 4, '统计分析菜单'),
('role:manage', '角色管理', 'MENU', NULL, 5, '角色管理菜单'),
('role:assign', '分配权限', 'BUTTON', 13, 1, '分配角色权限');

INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7),
(1, 8), (1, 9), (1, 10), (1, 11), (1, 12), (1, 13), (1, 14),
(2, 1), (2, 5), (2, 6), (2, 7), (2, 12);

INSERT INTO `category` (`name`, `parent_id`, `sort_order`, `description`) VALUES 
('计算机科学', NULL, 1, '涉及编程、算法、网络等'),
('编程语言', 1, 1, '各类编程语言书籍'),
('Java', 2, 1, 'Java相关书籍'),
('Python', 2, 2, 'Python相关书籍'),
('算法与数据结构', 1, 2, '算法与数据结构相关'),
('文学', NULL, 2, '包含小说、诗歌、散文等'),
('小说', 6, 1, '各类小说作品'),
('中国文学', 7, 1, '中国文学作品'),
('外国文学', 7, 2, '外国文学作品'),
('诗歌', 6, 2, '诗歌作品集'),
('历史', NULL, 3, '世界史、中国史等'),
('中国历史', 11, 1, '中国历史相关'),
('世界历史', 11, 2, '世界历史相关'),
('艺术', NULL, 4, '绘画、音乐、建筑等'),
('绘画', 14, 1, '绘画艺术相关'),
('音乐', 14, 2, '音乐艺术相关');

INSERT INTO `author` (`name`, `nationality`, `biography`, `birth_date`) VALUES 
('Bruce Eckel', '美国', '知名计算机作家，著有多部编程经典书籍', '1957-07-08 00:00:00'),
('Thomas H. Cormen', '美国', '计算机科学家，达特茅斯学院教授', '1956-01-01 00:00:00'),
('余华', '中国', '当代著名作家，代表作有《活着》《许三观卖血记》等', '1960-04-03 00:00:00'),
('沃尔特·艾萨克森', '美国', '著名传记作家，曾任CNN董事长', '1952-05-20 00:00:00');

INSERT INTO `book` (`isbn`, `barcode`, `title`, `author`, `category_id`, `publisher`, `stock`, `description`) VALUES 
('9787111213826', 'BC2024010100001', 'Java编程思想', 'Bruce Eckel', 3, '机械工业出版社', 10, '经典的Java学习书籍'),
('9787115275875', 'BC2024010100002', '算法导论', 'Thomas H. Cormen', 5, '人民邮电出版社', 5, '算法领域的圣经'),
('9787020049295', 'BC2024010100003', '活着', '余华', 8, '作家出版社', 15, '关于生命的苦难与韧性'),
('9787508633534', 'BC2024010100004', '史蒂夫·乔布斯传', '沃尔特·艾萨克森', 13, '中信出版社', 8, '苹果机器之父的传奇一生');

INSERT INTO `user_level` (`level_name`, `level_code`, `min_points`, `max_points`, `description`, `sort_order`) VALUES 
('青铜会员', 'BRONZE', 0, 99, '初始等级，享受基础服务', 1),
('白银会员', 'SILVER', 100, 499, '借阅期限延长3天', 2),
('黄金会员', 'GOLD', 500, 999, '可借阅数量+2本', 3),
('铂金会员', 'PLATINUM', 1000, 2999, '优先预约热门图书', 4),
('钻石会员', 'DIAMOND', 3000, 9999, '借阅期限延长7天，可借阅数量+5本', 5),
('至尊会员', 'SUPREME', 10000, 2147483647, '专属客服，所有特权', 6);

INSERT INTO `user` (`username`, `password`, `nickname`, `role`, `level_id`) VALUES 
('admin', '$2a$10$fa.gec.1JT6vxURK1ZexTONCkyQ0icROV5sBxtuzgr4iNyhiNmkru', '管理员', 'ADMIN', 1),
('user', '$2a$10$fa.gec.1JT6vxURK1ZexTONCkyQ0icROV5sBxtuzgr4iNyhiNmkru', '普通用户', 'USER', 1);

INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(1, 1),
(2, 2);

-- Table structure for sys_announcement
DROP TABLE IF EXISTS `sys_announcement`;
CREATE TABLE `sys_announcement` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '公告ID',
  `title` VARCHAR(200) NOT NULL COMMENT '公告标题',
  `content` TEXT NOT NULL COMMENT '公告内容',
  `type` VARCHAR(20) NOT NULL DEFAULT 'NORMAL' COMMENT '公告类型: NORMAL普通, IMPORTANT重要, URGENT紧急',
  `priority` INT NOT NULL DEFAULT 0 COMMENT '优先级，数字越大越优先',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0草稿, 1已发布, 2已下架',
  `publisher_id` BIGINT DEFAULT NULL COMMENT '发布人ID',
  `publisher_name` VARCHAR(50) DEFAULT NULL COMMENT '发布人姓名',
  `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间',
  `expire_time` DATETIME DEFAULT NULL COMMENT '过期时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`),
  KEY `idx_publish_time` (`publish_time`),
  KEY `idx_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统公告表';

-- Table structure for sys_notification
DROP TABLE IF EXISTS `sys_notification`;
CREATE TABLE `sys_notification` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '通知ID',
  `user_id` BIGINT NOT NULL COMMENT '接收用户ID',
  `title` VARCHAR(200) NOT NULL COMMENT '通知标题',
  `content` TEXT DEFAULT NULL COMMENT '通知内容',
  `type` VARCHAR(30) NOT NULL COMMENT '通知类型: ANNOUNCEMENT公告, BORROW_DUE借阅到期, RESERVATION_SUCCESS预约成功, BORROW_SUCCESS借阅成功, RETURN_SUCCESS归还成功, OVERDUE逾期提醒, SYSTEM系统通知',
  `related_type` VARCHAR(30) DEFAULT NULL COMMENT '关联业务类型: BOOK图书, BORROW_RECORD借阅记录, RESERVATION预约记录',
  `related_id` BIGINT DEFAULT NULL COMMENT '关联业务ID',
  `is_read` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已读: 0未读, 1已读',
  `read_time` DATETIME DEFAULT NULL COMMENT '阅读时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_user_read` (`user_id`, `is_read`),
  KEY `idx_type` (`type`),
  KEY `idx_create_time` (`create_time`),
  CONSTRAINT `fk_notification_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户通知消息表';

-- Seed announcements
INSERT INTO `sys_announcement` (`title`, `content`, `type`, `priority`, `status`, `publisher_id`, `publisher_name`, `publish_time`) VALUES 
('系统上线通知', '欢迎使用图书管理系统！本系统提供图书借阅、预约、评论等功能，祝您使用愉快！', 'NORMAL', 1, 1, 1, '管理员', NOW()),
('春节假期闭馆通知', '春节期间（2月10日-2月17日）图书馆闭馆，期间无法借阅和归还图书，请读者朋友们提前做好安排。祝大家新年快乐！', 'IMPORTANT', 10, 1, 1, '管理员', NOW());

-- 重新启用外键检查
SET FOREIGN_KEY_CHECKS = 1;
