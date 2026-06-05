-- 资讯表
CREATE TABLE `news` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `title` varchar(100) NOT NULL COMMENT '标题',
    `content` text NOT NULL COMMENT '内容',
    `cover_image` varchar(255) DEFAULT NULL COMMENT '封面图片',
    `author` varchar(50) NOT NULL COMMENT '作者',
    `category` varchar(50) NOT NULL COMMENT '分类',
    `views` int DEFAULT '0' COMMENT '浏览量',
    `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态：0-草稿 1-已发布 2-已下架',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否删除',
    PRIMARY KEY (`id`),
    KEY `idx_category` (`category`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资讯表';

-- 初始化数据
INSERT INTO `news` (`title`, `content`, `author`, `category`, `status`) VALUES
('汉服文化的起源与发展', '汉服，作为中国传统服饰...', '文化编辑', '文化历史', 1),
('如何挑选适合自己的汉服', '选择合适的汉服需要考虑...', '搭配顾问', '穿搭指南', 1),
('汉服面料知识详解', '常见的汉服面料包括...', '制衣师', '制作工艺', 1); 