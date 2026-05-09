-- 车票数据初始化脚本
-- 用于手动初始化基础车票数据

-- 清空现有数据（可选，谨慎使用）
-- TRUNCATE TABLE t_train_ticket;

-- 插入 G1 次列车数据（北京南 -> 上海虹桥）
INSERT INTO t_train_ticket (id, train_number, from_station, to_station, depart_date, depart_time, arrive_time, seat_type, price, total_seats, available_seats, status, create_time, update_time)
VALUES 
    (1, 'G1', '北京南', '上海虹桥', CURDATE() + INTERVAL 1 DAY, 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 08:30:00'), 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 12:30:00'), '商务座', 1748.00, 10, 10, 1, NOW(), NOW()),
    (2, 'G1', '北京南', '上海虹桥', CURDATE() + INTERVAL 1 DAY, 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 08:30:00'), 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 12:30:00'), '一等座', 933.00, 50, 50, 1, NOW(), NOW()),
    (3, 'G1', '北京南', '上海虹桥', CURDATE() + INTERVAL 1 DAY, 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 08:30:00'), 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 12:30:00'), '二等座', 553.00, 200, 200, 1, NOW(), NOW());

-- 插入 G2 次列车数据（上海虹桥 -> 北京南）
INSERT INTO t_train_ticket (id, train_number, from_station, to_station, depart_date, depart_time, arrive_time, seat_type, price, total_seats, available_seats, status, create_time, update_time)
VALUES 
    (4, 'G2', '上海虹桥', '北京南', CURDATE() + INTERVAL 1 DAY, 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 09:00:00'), 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 13:30:00'), '商务座', 1748.00, 10, 10, 1, NOW(), NOW()),
    (5, 'G2', '上海虹桥', '北京南', CURDATE() + INTERVAL 1 DAY, 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 09:00:00'), 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 13:30:00'), '一等座', 933.00, 50, 50, 1, NOW(), NOW()),
    (6, 'G2', '上海虹桥', '北京南', CURDATE() + INTERVAL 1 DAY, 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 09:00:00'), 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 13:30:00'), '二等座', 553.00, 200, 200, 1, NOW(), NOW());

-- 插入 G3 次列车数据（北京南 -> 广州南）
INSERT INTO t_train_ticket (id, train_number, from_station, to_station, depart_date, depart_time, arrive_time, seat_type, price, total_seats, available_seats, status, create_time, update_time)
VALUES 
    (7, 'G3', '北京南', '广州南', CURDATE() + INTERVAL 1 DAY, 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 08:00:00'), 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 16:30:00'), '商务座', 2735.00, 10, 10, 1, NOW(), NOW()),
    (8, 'G3', '北京南', '广州南', CURDATE() + INTERVAL 1 DAY, 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 08:00:00'), 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 16:30:00'), '一等座', 1380.00, 50, 50, 1, NOW(), NOW()),
    (9, 'G3', '北京南', '广州南', CURDATE() + INTERVAL 1 DAY, 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 08:00:00'), 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 16:30:00'), '二等座', 862.00, 200, 200, 1, NOW(), NOW());

-- 插入 G4 次列车数据（广州南 -> 北京西）
INSERT INTO t_train_ticket (id, train_number, from_station, to_station, depart_date, depart_time, arrive_time, seat_type, price, total_seats, available_seats, status, create_time, update_time)
VALUES 
    (10, 'G4', '广州南', '北京西', CURDATE() + INTERVAL 1 DAY, 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 09:00:00'), 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 17:30:00'), '商务座', 2735.00, 10, 10, 1, NOW(), NOW()),
    (11, 'G4', '广州南', '北京西', CURDATE() + INTERVAL 1 DAY, 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 09:00:00'), 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 17:30:00'), '一等座', 1380.00, 50, 50, 1, NOW(), NOW()),
    (12, 'G4', '广州南', '北京西', CURDATE() + INTERVAL 1 DAY, 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 09:00:00'), 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 17:30:00'), '二等座', 862.00, 200, 200, 1, NOW(), NOW());

-- 插入 G5 次列车数据（上海虹桥 -> 广州南）
INSERT INTO t_train_ticket (id, train_number, from_station, to_station, depart_date, depart_time, arrive_time, seat_type, price, total_seats, available_seats, status, create_time, update_time)
VALUES 
    (13, 'G5', '上海虹桥', '广州南', CURDATE() + INTERVAL 1 DAY, 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 10:00:00'), 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 17:00:00'), '商务座', 2171.00, 10, 10, 1, NOW(), NOW()),
    (14, 'G5', '上海虹桥', '广州南', CURDATE() + INTERVAL 1 DAY, 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 10:00:00'), 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 17:00:00'), '一等座', 1095.00, 50, 50, 1, NOW(), NOW()),
    (15, 'G5', '上海虹桥', '广州南', CURDATE() + INTERVAL 1 DAY, 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 10:00:00'), 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 17:00:00'), '二等座', 685.00, 200, 200, 1, NOW(), NOW());

-- 插入 D1 次列车数据（北京 -> 天津）
INSERT INTO t_train_ticket (id, train_number, from_station, to_station, depart_date, depart_time, arrive_time, seat_type, price, total_seats, available_seats, status, create_time, update_time)
VALUES 
    (16, 'D1', '北京', '天津', CURDATE() + INTERVAL 1 DAY, 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 07:00:00'), 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 07:35:00'), '一等座', 65.00, 100, 100, 1, NOW(), NOW()),
    (17, 'D1', '北京', '天津', CURDATE() + INTERVAL 1 DAY, 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 07:00:00'), 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 07:35:00'), '二等座', 54.50, 300, 300, 1, NOW(), NOW());

-- 插入 D2 次列车数据（天津 -> 北京）
INSERT INTO t_train_ticket (id, train_number, from_station, to_station, depart_date, depart_time, arrive_time, seat_type, price, total_seats, available_seats, status, create_time, update_time)
VALUES 
    (18, 'D2', '天津', '北京', CURDATE() + INTERVAL 1 DAY, 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 08:00:00'), 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 08:35:00'), '一等座', 65.00, 100, 100, 1, NOW(), NOW()),
    (19, 'D2', '天津', '北京', CURDATE() + INTERVAL 1 DAY, 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 08:00:00'), 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 08:35:00'), '二等座', 54.50, 300, 300, 1, NOW(), NOW());

-- 插入 Z1 次列车数据（北京西 -> 西安）
INSERT INTO t_train_ticket (id, train_number, from_station, to_station, depart_date, depart_time, arrive_time, seat_type, price, total_seats, available_seats, status, create_time, update_time)
VALUES 
    (20, 'Z1', '北京西', '西安', CURDATE() + INTERVAL 1 DAY, 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 21:00:00'), 
     CONCAT(CURDATE() + INTERVAL 2 DAY, ' 09:30:00'), '软卧', 525.00, 50, 50, 1, NOW(), NOW()),
    (21, 'Z1', '北京西', '西安', CURDATE() + INTERVAL 1 DAY, 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 21:00:00'), 
     CONCAT(CURDATE() + INTERVAL 2 DAY, ' 09:30:00'), '硬卧', 328.00, 150, 150, 1, NOW(), NOW()),
    (22, 'Z1', '北京西', '西安', CURDATE() + INTERVAL 1 DAY, 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 21:00:00'), 
     CONCAT(CURDATE() + INTERVAL 2 DAY, ' 09:30:00'), '硬座', 189.00, 200, 200, 1, NOW(), NOW());

-- 插入 T1 次列车数据（上海南 -> 昆明）
INSERT INTO t_train_ticket (id, train_number, from_station, to_station, depart_date, depart_time, arrive_time, seat_type, price, total_seats, available_seats, status, create_time, update_time)
VALUES 
    (23, 'T1', '上海南', '昆明', CURDATE() + INTERVAL 1 DAY, 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 18:00:00'), 
     CONCAT(CURDATE() + INTERVAL 2 DAY, ' 10:00:00'), '软卧', 680.00, 40, 40, 1, NOW(), NOW()),
    (24, 'T1', '上海南', '昆明', CURDATE() + INTERVAL 1 DAY, 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 18:00:00'), 
     CONCAT(CURDATE() + INTERVAL 2 DAY, ' 10:00:00'), '硬卧', 426.00, 120, 120, 1, NOW(), NOW()),
    (25, 'T1', '上海南', '昆明', CURDATE() + INTERVAL 1 DAY, 
     CONCAT(CURDATE() + INTERVAL 1 DAY, ' 18:00:00'), 
     CONCAT(CURDATE() + INTERVAL 2 DAY, ' 10:00:00'), '硬座', 251.00, 180, 180, 1, NOW(), NOW());
