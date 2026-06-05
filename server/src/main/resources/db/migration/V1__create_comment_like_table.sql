CREATE TABLE `comment_like` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `comment_id` bigint(20) NOT NULL COMMENT '评论ID',
    `user_id` bigint(20) NOT NULL COMMENT '用户ID',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_comment_user` (`comment_id`, `user_id`),
    KEY `idx_comment_id` (`comment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论点赞表'; 