-- 用户表
CREATE TABLE `user` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username` varchar(50) NOT NULL COMMENT '用户名',
    `password` varchar(100) NOT NULL COMMENT '密码',
    `nickname` varchar(50) COMMENT '昵称',
    `email` varchar(100) COMMENT '邮箱',
    `phone` varchar(20) COMMENT '手机号',
    `avatar` varchar(255) COMMENT '头像',
    `role` varchar(20) DEFAULT 'user' COMMENT '角色',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 汉服表
CREATE TABLE `hanfu_product` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `name` varchar(100) NOT NULL COMMENT '汉服名称',
    `description` text COMMENT '汉服描述',
    `price` decimal(10,2) NOT NULL COMMENT '价格',
    `stock` int NOT NULL DEFAULT '0' COMMENT '库存',
    `sales` int NOT NULL DEFAULT '0' COMMENT '销量',
    `dynasty` varchar(50) COMMENT '朝代',
    `style` varchar(50) COMMENT '款式',
    `material` varchar(50) COMMENT '材质',
    `season` varchar(20) COMMENT '适用季节',
    `size` varchar(20) COMMENT '尺码',
    `color` varchar(50) COMMENT '颜色',
    `images` text COMMENT '图片URL，多个用逗号分隔',
    `detail` text COMMENT '汉服详情HTML',
    `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态：0-下架 1-上架',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='汉服表';

-- 订单表
CREATE TABLE `order` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` bigint NOT NULL COMMENT '用户ID',
    `order_no` varchar(50) NOT NULL COMMENT '订单编号',
    `total_amount` decimal(10,2) NOT NULL COMMENT '订单总金额',
    `shipping_fee` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '运费',
    `actual_amount` decimal(10,2) NOT NULL COMMENT '实付金额',
    `shipping_address` varchar(255) NOT NULL COMMENT '收货地址',
    `receiver_name` varchar(50) NOT NULL COMMENT '收货人姓名',
    `receiver_phone` varchar(20) NOT NULL COMMENT '收货人电话',
    `remark` varchar(255) COMMENT '订单备注',
    `status` tinyint NOT NULL DEFAULT '0' COMMENT '订单状态：0-待付款 1-已付款 2-已发货 3-已完成 4-已取消',
    `payment_method` varchar(20) COMMENT '支付方式',
    `tracking_number` varchar(50) COMMENT '物流单号',
    `payment_time` datetime COMMENT '支付时间',
    `shipping_time` datetime COMMENT '发货时间',
    `completion_time` datetime COMMENT '完成时间',
    `cancellation_time` datetime COMMENT '取消时间',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 订单项表
CREATE TABLE `order_item` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_id` bigint NOT NULL COMMENT '订单ID',
    `product_id` bigint NOT NULL COMMENT '汉服ID',
    `product_name` varchar(100) NOT NULL COMMENT '汉服名称',
    `product_image` varchar(255) NOT NULL COMMENT '汉服图片',
    `price` decimal(10,2) NOT NULL COMMENT '汉服单价',
    `quantity` int NOT NULL COMMENT '购买数量',
    `subtotal` decimal(10,2) NOT NULL COMMENT '小计金额',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否删除',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单项表';

-- 购物车表
CREATE TABLE `shopping_cart` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` bigint NOT NULL COMMENT '用户ID',
    `product_id` bigint NOT NULL COMMENT '汉服ID',
    `quantity` int NOT NULL DEFAULT '1' COMMENT '数量',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_product` (`user_id`, `product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- 收货地址表
CREATE TABLE `address` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` bigint NOT NULL COMMENT '用户ID',
    `receiver_name` varchar(50) NOT NULL COMMENT '收货人姓名',
    `receiver_phone` varchar(20) NOT NULL COMMENT '收货人电话',
    `province` varchar(50) NOT NULL COMMENT '省份',
    `city` varchar(50) NOT NULL COMMENT '城市',
    `district` varchar(50) NOT NULL COMMENT '区县',
    `detail_address` varchar(255) NOT NULL COMMENT '详细地址',
    `is_default` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否默认地址',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收货地址表';

-- 汉服名人表
CREATE TABLE `hanfu_celebrity` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `name` varchar(100) NOT NULL COMMENT '名人姓名',
    `description` text COMMENT '名人描述',
    `image` varchar(255) COMMENT '名人图片',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='汉服名人表';

-- 汉服历史表
CREATE TABLE `hanfu_history` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `title` varchar(100) NOT NULL COMMENT '标题',
    `content` text NOT NULL COMMENT '内容',
    `image` varchar(255) COMMENT '图片',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='汉服历史表';

-- 汉服历史数据
INSERT INTO `hanfu_history` (`title`, `content`, `image`) VALUES
('汉服的起源与发展', '汉服，是汉族的传统服饰，起源于黄帝时期，历经夏、商、周、秦、汉等朝代的发展，形成了独特的服饰文化体系。汉服不仅是一种服饰，更是中华文化的重要载体。', '/upload/history/origin.jpg'),
('汉服的文化内涵', '汉服承载着丰富的文化内涵，体现了"天人合一"的哲学思想，展现了"礼"与"和"的文化精髓。汉服的形制、纹样、色彩都蕴含着深厚的文化寓意。', '/upload/history/culture.jpg'),
('汉服的礼仪制度', '汉服与礼仪制度密不可分，不同场合、不同身份都有相应的服饰规范。从冠服制度到日常穿着，都体现了严格的等级制度和礼仪规范。', '/upload/history/style.jpg'),
('汉服的现代传承', '在现代社会，汉服文化正在经历复兴。越来越多的人开始关注和传承汉服文化，让这一传统文化在现代生活中焕发新的生机。', '/upload/history/modern.jpg');