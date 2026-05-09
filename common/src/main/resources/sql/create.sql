-- 用户表
CREATE TABLE IF NOT EXISTS `t_user` (
    `id` BIGINT NOT NULL COMMENT 'ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码',
    `real_name` VARCHAR(50) COMMENT '真实姓名',
    `id_number` VARCHAR(18) COMMENT '身份证号',
    `phone` VARCHAR(11) COMMENT '手机号',
    `email` VARCHAR(50) COMMENT '邮箱',
    `status` TINYINT DEFAULT 1 COMMENT '状态 0-禁用 1-正常',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 乘客表
CREATE TABLE IF NOT EXISTS `t_passenger` (
    `id` BIGINT NOT NULL COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户 ID',
    `passenger_name` VARCHAR(50) NOT NULL COMMENT '乘客姓名',
    `id_type` VARCHAR(10) DEFAULT 'ID_CARD' COMMENT '证件类型',
    `id_number` VARCHAR(18) NOT NULL COMMENT '证件号码',
    `phone` VARCHAR(11) COMMENT '手机号',
    `passenger_type` TINYINT DEFAULT 1 COMMENT '乘客类型 1-成人 2-儿童 3-学生',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    UNIQUE KEY `uk_id_number` (`id_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='乘客表';

-- 车票表
CREATE TABLE IF NOT EXISTS `t_train_ticket` (
    `id` BIGINT NOT NULL COMMENT 'ID',
    `train_number` VARCHAR(20) NOT NULL COMMENT '车次号',
    `from_station` VARCHAR(50) NOT NULL COMMENT '出发站',
    `to_station` VARCHAR(50) NOT NULL COMMENT '到达站',
    `depart_date` DATE NOT NULL COMMENT '出发日期',
    `depart_time` DATETIME COMMENT '出发时间',
    `arrive_time` DATETIME COMMENT '到达时间',
    `seat_type` VARCHAR(20) NOT NULL COMMENT '席别类型',
    `price` DECIMAL(10,2) NOT NULL COMMENT '价格',
    `total_seats` INT NOT NULL COMMENT '总座位数',
    `available_seats` INT NOT NULL COMMENT '剩余座位数',
    `status` TINYINT DEFAULT 1 COMMENT '状态 0-停售 1-销售中',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_route_date` (`from_station`,`to_station`,`depart_date`),
    KEY `idx_train_number` (`train_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车票表';

-- 线路表
CREATE TABLE IF NOT EXISTS `t_route` (
    `id` BIGINT NOT NULL COMMENT 'ID',
    `route_code` VARCHAR(50) NOT NULL COMMENT '线路编码',
    `route_name` VARCHAR(100) NOT NULL COMMENT '线路名称',
    `status` TINYINT DEFAULT 1 COMMENT '状态 0-停用 1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_route_code` (`route_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='线路表';

-- 线路站点表
CREATE TABLE IF NOT EXISTS `t_route_station` (
    `id` BIGINT NOT NULL COMMENT 'ID',
    `route_id` BIGINT NOT NULL COMMENT '线路 ID',
    `station_id` BIGINT COMMENT '站点 ID',
    `station_code` VARCHAR(50) COMMENT '站点编码',
    `station_name` VARCHAR(50) NOT NULL COMMENT '站点名称',
    `order_index` INT NOT NULL COMMENT '顺序索引',
    `arrival_time` TIME COMMENT '到达时间',
    `departure_time` TIME COMMENT '发车时间',
    `stay_duration` INT COMMENT '停留时长 (分钟)',
    `distance_from_start` INT COMMENT '距起点距离 (公里)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_route_id` (`route_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='线路站点表';

-- 车次信息表
CREATE TABLE IF NOT EXISTS `t_train_info` (
    `id` BIGINT NOT NULL COMMENT 'ID',
    `train_number` VARCHAR(20) NOT NULL COMMENT '车次号',
    `route_id` BIGINT NOT NULL COMMENT '线路 ID',
    `train_type` VARCHAR(20) COMMENT '车型',
    `start_date` DATE NOT NULL COMMENT '开始日期',
    `end_date` DATE NOT NULL COMMENT '结束日期',
    `run_days` VARCHAR(7) DEFAULT '1111111' COMMENT '运行日期 1-运行 0-停运 (周一至周日)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_route_id` (`route_id`),
    UNIQUE KEY `uk_train_number` (`train_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车次信息表';

-- 订单表
CREATE TABLE IF NOT EXISTS `t_order` (
    `id` BIGINT NOT NULL COMMENT 'ID',
    `order_no` VARCHAR(50) NOT NULL COMMENT '订单号',
    `user_id` BIGINT NOT NULL COMMENT '用户 ID',
    `ticket_id` BIGINT NOT NULL COMMENT '车票 ID',
    `train_number` VARCHAR(20) NOT NULL COMMENT '车次号',
    `from_station` VARCHAR(50) NOT NULL COMMENT '出发站',
    `to_station` VARCHAR(50) NOT NULL COMMENT '到达站',
    `depart_time` DATETIME NOT NULL COMMENT '出发时间',
    `seat_type` VARCHAR(20) NOT NULL COMMENT '席别类型',
    `total_price` DECIMAL(10,2) NOT NULL COMMENT '总价',
    `status` TINYINT DEFAULT 1 COMMENT '状态 1-待支付 2-已支付 3-已取消 4-已退票',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `pay_time` DATETIME COMMENT '支付时间',
    `cancel_time` DATETIME COMMENT '取消时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_ticket_id` (`ticket_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 订单乘客关联表
CREATE TABLE IF NOT EXISTS `t_order_passenger` (
    `id` BIGINT NOT NULL COMMENT 'ID',
    `order_id` BIGINT NOT NULL COMMENT '订单 ID',
    `passenger_id` BIGINT COMMENT '乘客 ID',
    `passenger_name` VARCHAR(50) NOT NULL COMMENT '乘客姓名',
    `id_type` VARCHAR(10) DEFAULT 'ID_CARD' COMMENT '证件类型',
    `id_number` VARCHAR(18) NOT NULL COMMENT '证件号码',
    `seat_no` VARCHAR(10) COMMENT '座位号',
    `price` DECIMAL(10,2) NOT NULL COMMENT '票价',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单乘客关联表';


-- ============================================
-- 数据库索引优化脚本
-- 用于提升查询性能
-- ============================================

-- 订单表索引优化
ALTER TABLE t_order ADD INDEX idx_depart_time (depart_time);
ALTER TABLE t_order ADD INDEX idx_status (status);
ALTER TABLE t_order ADD INDEX idx_create_time (create_time);
ALTER TABLE t_order ADD INDEX idx_user_status (user_id, status);

-- 车票表索引优化
ALTER TABLE t_train_ticket ADD INDEX idx_depart_date_seat (depart_date, seat_type, available_seats);
ALTER TABLE t_train_ticket ADD INDEX idx_train_date (train_number, depart_date);
ALTER TABLE t_train_ticket ADD INDEX idx_route_date_seat (from_station, to_station, depart_date, seat_type);

-- 用户表索引优化
ALTER TABLE t_user ADD INDEX idx_create_time (create_time);

-- 乘客表索引优化（已有 user_id 和 id_number 索引）

-- 订单乘客关联表索引优化
ALTER TABLE t_order_passenger ADD INDEX idx_passenger_name (passenger_name);

-- 线路站点表索引优化
ALTER TABLE t_route_station ADD INDEX idx_station_code (station_code);
ALTER TABLE t_route_station ADD INDEX idx_order (route_id, order_index);

-- 查看索引使用情况
SHOW INDEX FROM t_order;
SHOW INDEX FROM t_train_ticket;
SHOW INDEX FROM t_user;
