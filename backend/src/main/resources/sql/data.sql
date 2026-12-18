-- 演示初始数据（教学用途）
-- 说明：下面两个账号是公开的测试账号，密码统一为 123456，password 字段存的是 BCrypt 哈希（不可逆）。
--       部署到真实环境时请删除/替换这两个账号，不要使用此处密码。
USE campus_lostfound;

INSERT INTO sys_user (username, password, real_name, phone, role, status) VALUES
('admin',    '$2b$10$klw6o7y/wBQEs9oEv7h8VOtGktbCHSOV89JrbuPnuDjojEliAYP5m', '管理员', '13800000000', 'admin', 1),
('student',  '$2b$10$klw6o7y/wBQEs9oEv7h8VOtGktbCHSOV89JrbuPnuDjojEliAYP5m', '张三',   '13900000000', 'user',  1);

INSERT INTO item_category (name, sort) VALUES
('证件卡片',1),('电子设备',2),('钥匙门锁',3),('书籍文具',4),('衣物配饰',5),('其他',6);

INSERT INTO lost_found_item (title, type, category_id, location, description, user_id, status) VALUES
('校园卡丢失', 'lost', 1, '图书馆一楼', '黑色卡套，姓名张三', 2, 'online'),
('拾到蓝牙耳机', 'found', 2, '食堂门口', '白色耳机，失主可联系', 1, 'online');
