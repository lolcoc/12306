-- 线路和站点数据初始化脚本
-- 用于演示基于线路的智能车票初始化

-- 1. 插入线路数据
INSERT INTO t_route (id, route_code, route_name, status, create_time, update_time) VALUES
(1, 'G1', '京沪高铁', 1, NOW(), NOW()),
(2, 'G3', '京广高铁', 1, NOW(), NOW()),
(3, 'G5', '沪昆高铁', 1, NOW(), NOW()),
(4, 'D1', '京津城际', 1, NOW(), NOW()),
(5, 'Z1', '京西直达', 1, NOW(), NOW());

-- 2. 插入线路站点数据（G1 - 京沪高铁）
INSERT INTO t_route_station (id, route_id, station_code, station_name, order_index, arrival_time, departure_time, stay_duration, distance_from_start, create_time, update_time) VALUES
(1, 1, 'BHN', '北京南', 1, NULL, '08:30:00', NULL, 0, NOW(), NOW()),
(2, 1, 'JNS', '济南西', 2, '09:30:00', '09:35:00', 5, 406, NOW(), NOW()),
(3, 1, 'XHD', '徐州东', 3, '10:30:00', '10:35:00', 5, 712, NOW(), NOW()),
(4, 1, 'NHN', '南京南', 4, '11:30:00', '11:35:00', 5, 1023, NOW(), NOW()),
(5, 1, 'SHH', '上海虹桥', 5, '12:30:00', NULL, NULL, 1318, NOW(), NOW());

-- 3. 插入线路站点数据（G3 - 京广高铁）
INSERT INTO t_route_station (id, route_id, station_code, station_name, order_index, arrival_time, departure_time, stay_duration, distance_from_start, create_time, update_time) VALUES
(6, 2, 'BHN', '北京西', 1, NULL, '08:00:00', NULL, 0, NOW(), NOW()),
(7, 2, 'SJP', '石家庄', 2, '09:00:00', '09:05:00', 5, 281, NOW(), NOW()),
(8, 2, 'ZZF', '郑州东', 3, '10:30:00', '10:35:00', 5, 693, NOW(), NOW()),
(9, 2, 'WHN', '武汉', 4, '12:30:00', '12:35:00', 5, 1229, NOW(), NOW()),
(10, 2, 'CSN', '长沙南', 5, '14:00:00', '14:05:00', 5, 1591, NOW(), NOW()),
(11, 2, 'GQI', '广州南', 6, '16:30:00', NULL, NULL, 2298, NOW(), NOW());

-- 4. 插入线路站点数据（G5 - 沪昆高铁）
INSERT INTO t_route_station (id, route_id, station_code, station_name, order_index, arrival_time, departure_time, stay_duration, distance_from_start, create_time, update_time) VALUES
(12, 3, 'SHH', '上海虹桥', 1, NULL, '10:00:00', NULL, 0, NOW(), NOW()),
(13, 3, 'HZD', '杭州东', 2, '10:30:00', '10:35:00', 5, 159, NOW(), NOW()),
(14, 3, 'NCD', '南昌西', 3, '12:30:00', '12:35:00', 5, 520, NOW(), NOW()),
(15, 3, 'KPY', '贵阳北', 4, '14:30:00', '14:35:00', 5, 1127, NOW(), NOW()),
(16, 3, 'KMM', '昆明南', 5, '17:00:00', NULL, NULL, 1505, NOW(), NOW());

-- 5. 插入线路站点数据（D1 - 京津城际）
INSERT INTO t_route_station (id, route_id, station_code, station_name, order_index, arrival_time, departure_time, stay_duration, distance_from_start, create_time, update_time) VALUES
(17, 4, 'BJP', '北京', 1, NULL, '07:00:00', NULL, 0, NOW(), NOW()),
(18, 4, 'TJP', '天津', 2, '07:35:00', NULL, NULL, 117, NOW(), NOW());

-- 6. 插入线路站点数据（Z1 - 京西直达）
INSERT INTO t_route_station (id, route_id, station_code, station_name, order_index, arrival_time, departure_time, stay_duration, distance_from_start, create_time, update_time) VALUES
(19, 5, 'BXP', '北京西', 1, NULL, '21:00:00', NULL, 0, NOW(), NOW()),
(20, 5, 'TYG', '太原', 2, '23:30:00', '23:35:00', 5, 508, NOW(), NOW()),
(21, 5, 'XAY', '西安', 3, '09:30:00', NULL, NULL, 1200, NOW(), NOW());

-- 7. 插入车次信息
INSERT INTO t_train_info (id, train_number, route_id, train_type, start_date, end_date, run_days, create_time, update_time) VALUES
(1, 'G1', 1, 'CRH380A', CURDATE(), DATE_ADD(CURDATE(), INTERVAL 365 DAY), '1111111', NOW(), NOW()),
(2, 'G3', 2, 'CRH380B', CURDATE(), DATE_ADD(CURDATE(), INTERVAL 365 DAY), '1111111', NOW(), NOW()),
(3, 'G5', 3, 'CRH380C', CURDATE(), DATE_ADD(CURDATE(), INTERVAL 365 DAY), '1111111', NOW(), NOW()),
(4, 'D1', 4, 'CRH3', CURDATE(), DATE_ADD(CURDATE(), INTERVAL 365 DAY), '1111111', NOW(), NOW()),
(5, 'Z1', 5, '25T', CURDATE(), DATE_ADD(CURDATE(), INTERVAL 365 DAY), '1111111', NOW(), NOW());

-- 查询验证
SELECT 
    r.route_code,
    r.route_name,
    COUNT(rs.id) as station_count,
    GROUP_CONCAT(rs.station_name ORDER BY rs.order_index SEPARATOR ' -> ') as stations
FROM t_route r
LEFT JOIN t_route_station rs ON r.id = rs.route_id
GROUP BY r.id, r.route_code, r.route_name;
