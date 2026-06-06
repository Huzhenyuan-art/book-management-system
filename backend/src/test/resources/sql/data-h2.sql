INSERT INTO sys_role (role_code, role_name, description) VALUES
('ADMIN', '管理员', '系统管理员，拥有所有权限'),
('USER', '普通用户', '普通用户，拥有基本借阅权限');

INSERT INTO sys_permission (permission_code, permission_name, resource_type, parent_id, sort_order, description) VALUES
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

INSERT INTO sys_role_permission (role_id, permission_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7),
(1, 8), (1, 9), (1, 10), (1, 11), (1, 12), (1, 13), (1, 14),
(2, 1), (2, 5), (2, 6), (2, 7), (2, 12);

INSERT INTO category (name, parent_id, sort_order, description) VALUES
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

INSERT INTO author (name, nationality, biography, birth_date) VALUES
('Bruce Eckel', '美国', '知名计算机作家，著有多部编程经典书籍', PARSEDATETIME('1957-07-08 00:00:00', 'yyyy-MM-dd HH:mm:ss')),
('Thomas H. Cormen', '美国', '计算机科学家，达特茅斯学院教授', PARSEDATETIME('1956-01-01 00:00:00', 'yyyy-MM-dd HH:mm:ss')),
('余华', '中国', '当代著名作家，代表作有《活着》《许三观卖血记》等', PARSEDATETIME('1960-04-03 00:00:00', 'yyyy-MM-dd HH:mm:ss')),
('沃尔特·艾萨克森', '美国', '著名传记作家，曾任CNN董事长', PARSEDATETIME('1952-05-20 00:00:00', 'yyyy-MM-dd HH:mm:ss'));

INSERT INTO book (isbn, barcode, title, author, category_id, publisher, publish_date, stock, description) VALUES
('9787111213826', 'BC2024010100001', 'Java编程思想', 'Bruce Eckel', 3, '机械工业出版社', PARSEDATETIME('2007-06-01', 'yyyy-MM-dd'), 10, '经典的Java学习书籍'),
('9787115275875', 'BC2024010100002', '算法导论', 'Thomas H. Cormen', 5, '人民邮电出版社', PARSEDATETIME('2013-01-01', 'yyyy-MM-dd'), 5, '算法领域的圣经'),
('9787020049295', 'BC2024010100003', '活着', '余华', 8, '作家出版社', PARSEDATETIME('2012-08-01', 'yyyy-MM-dd'), 15, '关于生命的苦难与韧性'),
('9787508633534', 'BC2024010100004', '史蒂夫·乔布斯传', '沃尔特·艾萨克森', 13, '中信出版社', PARSEDATETIME('2014-03-01', 'yyyy-MM-dd'), 8, '苹果机器之父的传奇一生');

INSERT INTO user_level (level_name, level_code, min_points, max_points, description, sort_order) VALUES
('青铜会员', 'BRONZE', 0, 99, '初始等级，享受基础服务', 1),
('白银会员', 'SILVER', 100, 499, '借阅期限延长3天', 2),
('黄金会员', 'GOLD', 500, 999, '可借阅数量+2本', 3),
('铂金会员', 'PLATINUM', 1000, 2999, '优先预约热门图书', 4),
('钻石会员', 'DIAMOND', 3000, 999999999, '借阅期限延长7天，可借阅数量+5本', 5),
('至尊会员', 'SUPREME', 100000, 2147483647, '专属客服，所有特权', 6);

INSERT INTO "user" (username, password, nickname, role, level_id) VALUES
('admin', '$2a$10$fa.gec.1JT6vxURK1ZexTONCkyQ0icROV5sBxtuzgr4iNyhiNmkru', '管理员', 'ADMIN', 3),
('user', '$2a$10$fa.gec.1JT6vxURK1ZexTONCkyQ0icROV5sBxtuzgr4iNyhiNmkru', '普通用户', 'USER', 1);

INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1),
(2, 2);

INSERT INTO sys_announcement (title, content, type, priority, status, publisher_id, publisher_name, publish_time) VALUES
('系统上线通知', '欢迎使用图书管理系统！本系统提供图书借阅、预约、评论等功能，祝您使用愉快！', 'NORMAL', 1, 1, 1, '管理员', CURRENT_TIMESTAMP),
('春节假期闭馆通知', '春节期间图书馆闭馆，期间无法借阅和归还图书，请读者朋友们提前做好安排。', 'IMPORTANT', 10, 1, 1, '管理员', CURRENT_TIMESTAMP);
