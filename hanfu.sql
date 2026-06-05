/*
 Navicat Premium Data Transfer

 Source Server         : 本地
 Source Server Type    : MySQL
 Source Server Version : 80200
 Source Host           : 127.0.0.1:3306
 Source Schema         : hanfu

 Target Server Type    : MySQL
 Target Server Version : 80200
 File Encoding         : 65001

 Date: 28/04/2025 10:54:17
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for address
-- ----------------------------
DROP TABLE IF EXISTS `address`;
CREATE TABLE `address`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `receiver_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '收货人姓名',
  `receiver_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '收货人电话',
  `province` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '省份',
  `city` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '城市',
  `district` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '区县',
  `detail_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '详细地址',
  `is_default` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否默认地址',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '收货地址表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of address
-- ----------------------------
INSERT INTO `address` VALUES (1, 1, '张三', '13800138000', '广东省', '深圳市', '南山区', '科技园南路XX号', 1, '2025-04-04 14:25:28', '2025-04-04 14:25:28', 0);
INSERT INTO `address` VALUES (2, 1, '李四', '13300223094', '天津市', '河西区', '', '长安街吉祥社区', 0, '2025-04-04 16:08:24', '2025-04-04 16:08:24', 0);

-- ----------------------------
-- Table structure for comment
-- ----------------------------
DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `target_id` bigint NOT NULL COMMENT '目标ID（可以是主题、商品、历史、工艺等）',
  `target_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '目标类型（topic, history, craft, celebrity等）',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '评论内容',
  `user_id` bigint NOT NULL COMMENT '评论者ID',
  `parent_id` bigint NULL DEFAULT NULL COMMENT '父评论ID',
  `reply_to` bigint NULL DEFAULT NULL COMMENT '回复目标用户ID',
  `like_count` int NOT NULL DEFAULT 0 COMMENT '点赞数',
  `reply_count` int NOT NULL DEFAULT 0 COMMENT '回复数量',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态（1:正常, 0:删除）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_target`(`target_id` ASC, `target_type` ASC) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_parent`(`parent_id` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '通用评论表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of comment
-- ----------------------------
INSERT INTO `comment` VALUES (1, 1, 'topic', '是的', 1, NULL, NULL, 1, 1, 1, '2025-03-29 14:25:25', '2025-04-26 09:22:18', 0);
INSERT INTO `comment` VALUES (2, 1, 'topic', '测试', 1, NULL, NULL, 0, 0, 1, '2025-04-04 14:04:16', '2025-04-04 14:04:16', 0);
INSERT INTO `comment` VALUES (3, 7, 'history', '测试', 1, NULL, NULL, 1, 1, 1, '2025-04-25 21:50:14', '2025-04-25 22:14:34', 0);
INSERT INTO `comment` VALUES (4, 2, 'topic', '测试', 1, NULL, NULL, 1, 0, 1, '2025-04-25 22:06:49', '2025-04-25 22:06:49', 0);
INSERT INTO `comment` VALUES (6, 7, 'history', '测试', 1, 3, 1, 0, 0, 1, '2025-04-25 22:14:34', '2025-04-25 22:14:34', 0);
INSERT INTO `comment` VALUES (7, 5, 'celebrity', '测试', 1, NULL, NULL, 0, 1, 1, '2025-04-25 22:14:51', '2025-04-26 16:53:23', 0);
INSERT INTO `comment` VALUES (8, 2, 'craft', '测试', 1, NULL, NULL, 0, 1, 1, '2025-04-25 22:15:00', '2025-04-25 22:18:23', 0);
INSERT INTO `comment` VALUES (9, 2, 'craft', '测试', 1, 8, 1, 0, 0, 1, '2025-04-25 22:18:23', '2025-04-25 22:18:23', 0);
INSERT INTO `comment` VALUES (10, 1, 'topic', '测试', 1, 1, 1, 0, 0, 1, '2025-04-26 09:22:18', '2025-04-26 09:22:18', 0);
INSERT INTO `comment` VALUES (11, 5, 'celebrity', '测', 1, 7, 1, 0, 0, 1, '2025-04-26 16:53:23', '2025-04-26 16:53:23', 0);
INSERT INTO `comment` VALUES (12, 3, 'craft', '测试', 7, NULL, NULL, 1, 1, 1, '2025-04-27 17:45:33', '2025-04-27 17:46:28', 0);
INSERT INTO `comment` VALUES (13, 3, 'craft', '测试', 7, 12, 7, 0, 0, 1, '2025-04-27 17:46:28', '2025-04-27 17:46:28', 0);
INSERT INTO `comment` VALUES (14, 8, 'celebrity', '测试', 7, NULL, NULL, 1, 1, 1, '2025-04-27 17:59:54', '2025-04-27 18:00:04', 0);
INSERT INTO `comment` VALUES (15, 8, 'celebrity', '测试', 7, 14, 7, 0, 0, 1, '2025-04-27 18:00:04', '2025-04-27 18:00:04', 0);
INSERT INTO `comment` VALUES (16, 6, 'celebrity', 'ceshi', 1, NULL, NULL, 0, 1, 1, '2025-04-28 10:34:49', '2025-04-28 10:34:58', 0);
INSERT INTO `comment` VALUES (17, 6, 'celebrity', 'huida', 1, 16, 1, 0, 0, 1, '2025-04-28 10:34:58', '2025-04-28 10:34:58', 0);

-- ----------------------------
-- Table structure for comment_like
-- ----------------------------
DROP TABLE IF EXISTS `comment_like`;
CREATE TABLE `comment_like`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `comment_id` bigint NOT NULL COMMENT '评论ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_comment_user`(`comment_id` ASC, `user_id` ASC) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '评论点赞表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of comment_like
-- ----------------------------
INSERT INTO `comment_like` VALUES (3, 1, 1, '2025-04-24 17:00:08');
INSERT INTO `comment_like` VALUES (4, 4, 1, '2025-04-25 22:06:56');
INSERT INTO `comment_like` VALUES (5, 3, 1, '2025-04-25 22:14:22');
INSERT INTO `comment_like` VALUES (6, 12, 7, '2025-04-27 17:45:36');
INSERT INTO `comment_like` VALUES (7, 14, 7, '2025-04-27 17:59:56');

-- ----------------------------
-- Table structure for favorite
-- ----------------------------
DROP TABLE IF EXISTS `favorite`;
CREATE TABLE `favorite`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `target_id` bigint NOT NULL COMMENT '目标ID',
  `target_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '目标类型',
  `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_target`(`user_id` ASC, `target_id` ASC, `target_type` ASC, `deleted` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_target`(`target_id` ASC, `target_type` ASC) USING BTREE,
  CONSTRAINT `fk_favorite_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 24 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '通用收藏表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of favorite
-- ----------------------------
INSERT INTO `favorite` VALUES (10, 1, 5, 'celebrity', 0, '2025-04-24 17:27:12', '2025-04-24 17:27:12');
INSERT INTO `favorite` VALUES (21, 1, 2, 'craft', 0, '2025-04-25 19:43:49', '2025-04-25 19:43:49');
INSERT INTO `favorite` VALUES (22, 1, 2, 'activity', 0, '2025-04-27 12:41:24', '2025-04-27 12:41:24');
INSERT INTO `favorite` VALUES (23, 7, 3, 'activity', 0, '2025-04-27 17:45:17', '2025-04-27 17:45:17');
INSERT INTO `favorite` VALUES (25, 1, 7, 'history', 0, '2025-04-28 10:40:59', '2025-04-28 10:40:59');

-- ----------------------------
-- Table structure for forum_topic
-- ----------------------------
DROP TABLE IF EXISTS `forum_topic`;
CREATE TABLE `forum_topic`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '主题标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '主题内容',
  `cover_image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '封面图片',
  `user_id` bigint NOT NULL COMMENT '发布用户ID',
  `view_count` int NULL DEFAULT 0 COMMENT '浏览次数',
  `comment_count` int NULL DEFAULT 0 COMMENT '评论数量',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE,
  CONSTRAINT `fk_topic_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '论坛主题表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of forum_topic
-- ----------------------------
INSERT INTO `forum_topic` VALUES (1, '这是一个帖子呢', '关于汉服相关的知识交流，参与者来来来', '', 1, 105, 2, 1, '2025-03-28 21:33:13', '2025-04-28 10:42:09', 0);
INSERT INTO `forum_topic` VALUES (2, '【天风环佩】追忆先生—《溪山琴况文集》', '\n溪山琴况生平\n溪山琴况\n别名：天风环佩\n民族：汉\n籍贯：安徽宿州\n天风环佩（溪山琴况），名皆源自古琴曲，\n生于1977年，逝于2007年10月28日上午九点五十分，\n卒年30岁。\n生前任天汉民族文化管理员职务，一直致力于汉服及中国传统文化的复兴事业。\n作为汉服运动的领袖人物之一，他最早提出了将汉服运动与传统节日复兴相结合的理念，并积极动员参与了方案的制定、讨论和最后的完成推广，受到了热爱传统民族文化的爱好者们广泛的响应，取得了较好的社会效果。此外，他所倡导提出并操作执行的中式学位服和奥运礼服方案，也受到了社会各界的好评。天风环佩对于汉服运动的发展做出了重要贡献，取得了重大的推动意义和社会影响。汉服运动和中国传统文化在他的引领下焕发出了勃勃生机，并且有了一个好的前景和未来。\n他参与制定的方案有：《冠（笄）之礼（汉民族青年男女成人礼）操作方案（附图解）》、《汉民族传统仪礼“婚礼”操作方案（附图解）》、《天汉民族文化网、百度汉服吧“中国式学位服”服饰倡议及设计方案（图）》、《天汉民族文化网、百度汉服吧《2008年北京奥运会华服倡议及设计方案》》、《慎终追远、民德归厚——汉民族传统礼仪“祭礼”操作方案》、《“民族传统节日复兴计划”系列方案》等等，皆凝聚了他和同仁们的心血。他以他长远的目光，为天汉民族文化网接下来的发展做出了系统的规划。\n天风环佩自始至终，心系华夏，笔耕不辍，他首倡的冠笄礼计画、华夏正婚礼计画、中国式学位服计画、奥运礼服计画均获得社会广泛关注和赞誉，天风弥留之际，仍留下如下遗言：“华夏复兴，天风魂牵梦绕，至死不忘育我民族，死后怎舍梦裏衣冠。始于衣冠，再造华夏，同袍之责，我心之愿。华夏复兴，同胞幸福，天风叩祈苍天。”拳拳之心，即日月亦为之动容！他案头笔记中，仍留存著华夏昏礼修改稿、中国式学位服第二稿、奥运礼服设计稿等，而如今笔墨尚新，斯人已去，怎不令人扼腕拭目，长嗟短叹！\n![图片](/uploads/topic/content/2025/04/05/51f0a674976341b380ed9b146b576011.jpg)\n', '/uploads/topic/cover/2025/04/05/f416a89e6dd6494b97bbd457df73c1a8.jpg', 1, 26, 0, 1, '2025-04-05 10:39:07', '2025-04-28 10:42:04', 0);

-- ----------------------------
-- Table structure for hanfu_activity
-- ----------------------------
DROP TABLE IF EXISTS `hanfu_activity`;
CREATE TABLE `hanfu_activity`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '描述',
  `cover_image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '封面图片',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '活动地点',
  `organizer` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '主办方',
  `contact` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '联系方式',
  `max_participants` int NOT NULL COMMENT '最大参与人数',
  `current_participants` int NULL DEFAULT 0 COMMENT '当前参与人数',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态：0-未开始，1-进行中，2-已结束',
  `sort` int NULL DEFAULT 0 COMMENT '排序',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '汉服活动' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of hanfu_activity
-- ----------------------------
INSERT INTO `hanfu_activity` VALUES (1, '2024春季汉服文化节', '一场以汉服为主题的文化盛宴，展示传统汉服之美，传承中华文化精髓。春季汉服文化节将举办多项精彩活动：1. 汉服展示秀 2. 传统礼仪展演 3. 古风市集 4. 茶艺表演 5. 传统手工艺工作坊', '/upload/activity/activity1.png', '2024-04-01 09:00:00', '2024-04-03 18:00:00', '杭州西湖文化广场', '杭州汉服协会', '0571-88888888', 204, 120, 1, 1, NULL, '2025-04-27 12:16:23');
INSERT INTO `hanfu_activity` VALUES (2, '汉服摄影大赛', '寻找最美汉服照，展现传统与现代的完美融合。参赛内容：1. 古风人像 2. 汉服街拍 3. 传统节日 4. 生活汉服。丰厚奖金等你来拿！', '/upload/activity/activity2.png', '2024-03-15 00:00:00', '2024-04-15 23:59:59', '线上活动', '中国汉服摄影协会', 'photo@hanfu.com', 502, 256, 1, 2, NULL, '2025-04-27 08:59:07');
INSERT INTO `hanfu_activity` VALUES (3, '汉服制作工坊', '零基础学习汉服制作，体验传统服饰制作的乐趣。课程内容：1. 汉服基础知识 2. 制衣工具使用 3. 基础缝纫技巧 4. 汉服款式制作 5. 配饰制作', '/upload/activity/activity3.png', '2024-05-01 09:30:00', '2024-05-03 17:30:00', '苏州市姑苏区文化中心', '苏州汉服文化协会', '0512-66666666', 30, 25, 1, 3, NULL, NULL);
INSERT INTO `hanfu_activity` VALUES (4, '端午汉服雅集', '在端午佳节，着汉服，品香茗，诵诗词，感受传统文化魅力。活动内容：1. 汉服展示 2. 香道体验 3. 诗词吟诵 4. 投壶游戏 5. 包粽子活动', '/upload/activity/activity4.png', '2024-06-10 10:00:00', '2024-06-10 17:00:00', '南京夫子庙文化区', '南京文化传承协会', '025-77777777', 100, 80, 1, 4, NULL, NULL);
INSERT INTO `hanfu_activity` VALUES (5, '汉服夜市游园会', '夜幕下的汉服盛会，体验不一样的古风夜生活。活动亮点：1. 汉服夜景拍摄 2. 古风市集 3. 传统小吃 4. 花灯制作 5. 古乐表演', '/upload/activity/activity5.png', '2024-07-15 18:00:00', '2024-07-15 22:00:00', '西安大唐不夜城', '西安文化旅游局', '029-55555555', 200, 150, 1, 5, NULL, NULL);
INSERT INTO `hanfu_activity` VALUES (6, '七夕汉服相亲会', '穿汉服，寻有缘人，在最浪漫的七夕邂逅真爱。活动内容：1. 汉服着装指导 2. 古风游戏互动 3. 茶艺品鉴 4. 才艺展示 5. 自由交流', '/upload/activity/activity6.png', '2024-08-22 14:00:00', '2024-08-22 20:00:00', '成都锦里古街', '成都青年汉服会', '028-99999999', 100, 60, 1, 6, NULL, NULL);

-- ----------------------------
-- Table structure for hanfu_category
-- ----------------------------
DROP TABLE IF EXISTS `hanfu_category`;
CREATE TABLE `hanfu_category`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '种类名称',
  `code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '种类编码',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '种类描述',
  `sort` int NULL DEFAULT 0 COMMENT '排序号',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_code`(`code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '汉服种类表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of hanfu_category
-- ----------------------------
INSERT INTO `hanfu_category` VALUES (1, '日常汉服', 'DAILY', '适合日常穿着的传统汉服', 1, 1, '2025-03-27 15:03:49', '2025-03-27 15:03:49');
INSERT INTO `hanfu_category` VALUES (2, '礼服汉服', 'FORMAL', '用于重要场合的正式汉服', 2, 1, '2025-03-27 15:03:49', '2025-03-27 15:03:49');
INSERT INTO `hanfu_category` VALUES (3, '婚礼汉服', 'WEDDING', '专门用于婚礼的传统汉服', 3, 1, '2025-03-27 15:03:49', '2025-03-27 15:03:49');
INSERT INTO `hanfu_category` VALUES (4, '节日汉服', 'FESTIVAL', '在传统节日穿着的特色汉服', 4, 1, '2025-03-27 15:03:49', '2025-03-27 15:03:49');
INSERT INTO `hanfu_category` VALUES (6, '儿童汉服', 'CHILDREN', '专门为儿童设计的汉服', 6, 1, '2025-03-27 15:03:49', '2025-03-27 15:03:49');
INSERT INTO `hanfu_category` VALUES (7, '配饰', 'ACCESSORIES', '汉服搭配的传统配饰', 7, 1, '2025-03-27 15:03:49', '2025-03-27 15:03:49');
INSERT INTO `hanfu_category` VALUES (8, '鞋履', 'SHOES', '与汉服相配的传统鞋履', 8, 1, '2025-03-27 15:03:49', '2025-03-27 15:03:49');
INSERT INTO `hanfu_category` VALUES (10, '阿松大', 'asd', '', 0, 1, '2025-04-27 13:14:36', '2025-04-27 13:14:36');

-- ----------------------------
-- Table structure for hanfu_celebrity
-- ----------------------------
DROP TABLE IF EXISTS `hanfu_celebrity`;
CREATE TABLE `hanfu_celebrity`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '名人姓名',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '名人描述',
  `image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '名人图片',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '汉服名人表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of hanfu_celebrity
-- ----------------------------
INSERT INTO `hanfu_celebrity` VALUES (5, '徐娇', '著名演员，汉服文化推广者，致力于汉服文化的传播与推广。', '/upload/celebrity/xujiao.jpg', '2025-03-27 11:13:11', '2025-03-27 11:13:11', 0);
INSERT INTO `hanfu_celebrity` VALUES (6, '方文山', '著名作词人，汉服文化爱好者，多次在公开场合穿着汉服。', '/upload/celebrity/fangwenshan.jpg', '2025-03-27 11:13:11', '2025-03-27 11:13:11', 0);
INSERT INTO `hanfu_celebrity` VALUES (7, '李子柒', '知名视频创作者，以汉服为特色，向世界展示中国传统文化。', '/upload/celebrity/liziqi.jpg', '2025-03-27 11:13:11', '2025-03-27 11:13:11', 0);
INSERT INTO `hanfu_celebrity` VALUES (8, '张艺兴', '著名歌手、演员，多次在重要场合穿着汉服，推广传统文化。', '/upload/celebrity/zhangyixing.jpg', '2025-03-27 11:13:11', '2025-03-27 11:13:11', 0);

-- ----------------------------
-- Table structure for hanfu_craft
-- ----------------------------
DROP TABLE IF EXISTS `hanfu_craft`;
CREATE TABLE `hanfu_craft`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '内容',
  `cover_image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '封面图片',
  `dynasty` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '朝代',
  `sort` int NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '汉服制作工艺' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of hanfu_craft
-- ----------------------------
INSERT INTO `hanfu_craft` VALUES (1, '立领对襟汉服制作工艺', '立领对襟汉服是一种传统的汉服款式，其特点是立起的衣领和对称的前襟。制作步骤包括：1. 裁剪面料 2. 制作立领 3. 缝制对襟 4. 装袖子 5. 收边处理。需要注意领子的挺括度和对襟的对称性。 ', '/upload/craft/craft1.png', '唐朝', 1, 1, '2025-03-27 18:02:38', '2025-04-27 13:21:31');
INSERT INTO `hanfu_craft` VALUES (2, '大袖衫制作技艺', '大袖衫是汉服中最具特色的款式之一，其特点是宽大的袖子。制作要点：1. 选用适合的面料 2. 精确的袖型裁剪 3. 袖口处理 4. 衣身与袖子的连接 5. 整体造型的把控。', '/upload/craft/craft2.png', '宋朝', 2, 1, '2025-03-27 18:02:41', '2025-03-27 18:03:07');
INSERT INTO `hanfu_craft` VALUES (3, '交领襦裙制作方法', '交领襦裙是汉服中最基础的女装款式。制作流程：1. 襦的制作（上衣）2. 裙子的裁剪与缝制 3. 领子的交叉处理 4. 系带的制作与安装 5. 整体搭配与调整。', '/upload/craft/craft3.png', '明朝', 3, 1, '2025-03-27 18:02:44', '2025-03-27 18:03:07');
INSERT INTO `hanfu_craft` VALUES (4, '马面裙制作工艺', '马面裙是一种独特的汉服裙装，其特点是裙褶的特殊处理。制作步骤：1. 裙片的裁剪 2. 褶皱的打制 3. 腰带的制作 4. 裙身的组装 5. 细节的修饰。', '/upload/craft/craft4.png', '清朝', 4, 1, '2025-03-27 18:02:47', '2025-03-27 18:03:07');
INSERT INTO `hanfu_craft` VALUES (5, '对襟半臂制作技法', '对襟半臂是一种夏季常见的汉服短衣。制作要点：1. 面料选择 2. 衣身裁剪 3. 半臂袖的制作 4. 领口处理 5. 整体修饰。', '/upload/craft/craft5.png', '明朝', 5, 1, '2025-03-27 18:02:53', '2025-03-27 18:03:07');
INSERT INTO `hanfu_craft` VALUES (6, '曲裾制作工艺详解', '曲裾是一种优雅的汉服下摆造型。制作流程：1. 下摆弧度的设计 2. 裁剪技巧 3. 缝制方法 4. 衣边处理 5. 整体效果调整。', '/upload/craft/craft6.png', '汉朝', 6, 1, '2025-03-27 18:02:55', '2025-03-27 18:03:07');
INSERT INTO `hanfu_craft` VALUES (7, '褙子制作技艺传承', '褙子是一种传统的汉服外套。制作步骤：1. 面料搭配 2. 纹样设计 3. 裁剪要点 4. 缝制技巧 5. 装饰细节。', '/upload/craft/craft7.png', '唐朝', 7, 1, '2025-03-27 18:02:58', '2025-03-27 18:03:07');
INSERT INTO `hanfu_craft` VALUES (8, '汉服盘扣制作方法', '盘扣是汉服中重要的装饰和功能配件。制作要点：1. 绳结的选择 2. 盘扣的编织 3. 尺寸的把控 4. 安装方法 5. 实用性测试。', '/upload/craft/craft8.png', '宋朝', 8, 1, '2025-03-27 18:03:00', '2025-03-27 18:03:07');
INSERT INTO `hanfu_craft` VALUES (9, '汉服绣花工艺', '绣花是汉服装饰中的精髓。制作流程：1. 图案设计 2. 绣线选择 3. 绣法运用 4. 针法技巧 5. 成品保养。', '/upload/craft/craft9.png', '明朝', 9, 1, '2025-03-27 18:03:02', '2025-03-27 18:03:07');
INSERT INTO `hanfu_craft` VALUES (10, '汉服配色技艺', '合理的配色对汉服整体效果至关重要。要点包括：1. 传统色彩搭配原则 2. 面料质地的选择 3. 季节性考虑 4. 场合适用性 5. 个人气质搭配。', '/upload/craft/craft10.png', '清朝', 10, 1, '2025-03-27 18:03:07', '2025-03-27 18:03:07');

-- ----------------------------
-- Table structure for hanfu_history
-- ----------------------------
DROP TABLE IF EXISTS `hanfu_history`;
CREATE TABLE `hanfu_history`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '内容',
  `image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '图片',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '汉服历史表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of hanfu_history
-- ----------------------------
INSERT INTO `hanfu_history` VALUES (7, '汉服的起源与发展', '汉服，是汉族的传统服饰，起源于黄帝时期，历经夏、商、周、秦、汉等朝代的发展，形成了独特的服饰文化体系。汉服不仅是一种服饰，更是中华文化的重要载体。', '/upload/history/origin.jpg', '2025-03-27 13:29:36', '2025-03-27 13:29:36', 0);
INSERT INTO `hanfu_history` VALUES (8, '汉服的文化内涵', '汉服承载着丰富的文化内涵，体现了\"天人合一\"的哲学思想，展现了\"礼\"与\"和\"的文化精髓。汉服的形制、纹样、色彩都蕴含着深厚的文化寓意。', '/upload/history/culture.jpg', '2025-03-27 13:29:36', '2025-03-27 13:29:36', 0);
INSERT INTO `hanfu_history` VALUES (9, '汉服的礼仪制度', '### 汉服礼仪文化体系解析与当代实践指南\r\n\r\n#### 一、历史形制与等级规范\r\n**（1）色彩等级制度**\r\n- 唐代规制：三品以上着紫色，五品以上服绯色，形成\"紫绯朱紫\"的官服色谱体系\r\n- 明代制度：明黄为皇家专属色，官员补服色彩依品级递进\r\n\r\n**（2）纹样象征系统**\r\n| 纹样类型 | 使用对象       | 文化内涵                 |\r\n|----------|----------------|--------------------------|\r\n| 五爪龙纹 | 皇帝           | 天子象征                 |\r\n| 凤鸟纹   | 皇后/妃嫔      | 女性尊贵地位             |\r\n| 补子纹样 | 文武官员       | 文鹤武麟，一品仙鹤二品锦鸡 |\r\n\r\n**（3）材质身份标识**\r\n- 贵族：云锦/妆花缎/真红罗等顶级丝织物\r\n- 平民：苎麻/葛布/粗棉布为主\r\n\r\n#### 二、传统礼仪场合着装规范\r\n**（1）五礼对应形制**\r\n| 礼仪类型 | 典型形制                | 特殊要求                     |\r\n|----------|-------------------------|------------------------------|\r\n| 吉礼     | 玄端/直裾深衣           | 素色无纹，玉藻垂珩           |\r\n| 凶礼     | 素纱深衣                | 禁簪缨佩饰，腰绖垂首         |\r\n| 嘉礼     | 明制九翟冠/霞帔坠       | 珠翠满饰，锦绶垂珰           |\r\n\r\n**（2）日常穿戴规范**\r\n- 交领原则：右衽为尊，左衽为丧/夷\r\n- 腰带制度：士人绅带垂穗，武官革带宽三指\r\n- 袖型规制：广袖垂腕，窄袖便行\r\n\r\n#### 三、现代实践创新原则\r\n**（1）形制守正指南**\r\n- 禁忌搭配：曲裾+马面裙（跨朝代）、齐胸襦裙+比甲（季节错位）\r\n- 剪裁标准：交领自然垂坠，马面裙门对齐中缝\r\n\r\n**（2）场合适配方案**\r\n| 场合类型   | 推荐形制                | 禁忌要点                     |\r\n|------------|-------------------------|------------------------------|\r\n| 传统婚礼   | 明制圆领袍/袄裙         | 禁用素白/玄色主服           |\r\n| 祭祀典礼   | 玄端/直裾深衣           | 忌短打露肤                  |\r\n| 日常出行   | 宋褙子/唐圆领袍         | 避免曳地长裙                |\r\n\r\n**（3）行为礼仪规范**\r\n- 立容：广袖叠置，手隐袖中\r\n- 坐仪：正坐跽跪，忌箕踞\r\n- 行礼：\r\n  - 揖礼：男子左手压右手，女子右手压左手\r\n  - 万福：右手覆左手，微屈膝\r\n\r\n#### 四、配饰与仪容体系\r\n**（1）头饰规制**\r\n- 男子：及冠戴四方巾/东坡巾，未冠束网巾\r\n- 女子：已婚梳高髻插六翟冠梳，未婚垂鬟戴珠花\r\n\r\n**（2）足衣制度**\r\n- 正式场合：翘头履（汉）/云头靴（明）\r\n- 禁忌：露趾凉鞋、运动跑鞋\r\n\r\n**（3）妆容规范**\r\n- 女子：点绛唇，远山眉，禁用浓艳烟熏妆\r\n- 男子：净面修髯，束发戴冠\r\n- 特殊要求：纹身需完全遮盖\r\n\r\n#### 五、当代发展与创新争议\r\n**（1）改良方向**\r\n- 支持改良：隐形拉链、防滑肩带、可调节襦裙带\r\n- 传统坚持：全系带设计、平面剪裁、天然染料\r\n\r\n**（2）文化融合边界**\r\n- 可接受：汉元素时装、简约腕饰\r\n- 争议点：混搭洛丽塔元素、外穿羽绒服\r\n\r\n#### 六、研习实践建议\r\n**（1）典籍研习**\r\n- 基础文献：《大明会典·冠服志》《朱子家礼》\r\n- 现代指南：《汉服着装指南（2023共识版）》\r\n\r\n**（2）实践路径**\r\n- 参与活动：汉服社\"释奠礼\"\"及笄礼\"复原\r\n- 关注节庆：中国华服日、西塘汉服文化周\r\n\r\n**（3）核心理念**\r\n- 衣礼偕行：形制考究与精神传承并重\r\n- 创新原则：尊重本源，适度改良，避免形式主义\r\n\r\n【图示建议】可配合传统纹样矢量图、历代服饰形制对比图、礼仪动作示意图进行可视化呈现，增强理解深度。', '/upload/history/style.jpg', '2025-03-27 13:29:36', '2025-03-27 13:58:15', 0);
INSERT INTO `hanfu_history` VALUES (10, '汉服的现代传承', '在现代社会，汉服文化正在经历复兴。越来越多的人开始关注和传承汉服文化，让这一传统文化在现代生活中焕发新的生机。', '/upload/history/modern.jpg', '2025-03-27 13:29:36', '2025-03-27 13:29:36', 0);

-- ----------------------------
-- Table structure for hanfu_product
-- ----------------------------
DROP TABLE IF EXISTS `hanfu_product`;
CREATE TABLE `hanfu_product`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '商品名称',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '商品描述',
  `category_id` bigint NULL DEFAULT NULL COMMENT '种类ID',
  `price` decimal(10, 2) NOT NULL COMMENT '价格',
  `stock` int NOT NULL DEFAULT 0 COMMENT '库存',
  `sales` int NOT NULL DEFAULT 0 COMMENT '销量',
  `dynasty` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '朝代',
  `style` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '款式',
  `material` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '材质',
  `season` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '适用季节',
  `size` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '尺码',
  `color` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '颜色',
  `images` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '图片URL，多个用逗号分隔',
  `detail` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '商品详情HTML',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-下架 1-上架',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_category`(`category_id` ASC) USING BTREE,
  CONSTRAINT `fk_category` FOREIGN KEY (`category_id`) REFERENCES `hanfu_category` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '汉服商品表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of hanfu_product
-- ----------------------------
INSERT INTO `hanfu_product` VALUES (4, '明制襦裙', '明代风格的襦裙，采用优质面料制作', 2, 299.10, 199, 0, NULL, NULL, NULL, NULL, NULL, NULL, '/upload/products/mingzhi.jpg', NULL, 1, '2025-03-27 11:13:56', '2025-04-28 10:07:42', 0);
INSERT INTO `hanfu_product` VALUES (5, '汉制深衣', '汉代风格的深衣，典雅大方', 2, 399.00, 50, 0, NULL, NULL, NULL, NULL, NULL, NULL, '/upload/products/hanzhi.jpg', NULL, 1, '2025-03-27 11:13:56', '2025-04-28 10:34:35', 0);
INSERT INTO `hanfu_product` VALUES (6, '唐制齐胸襦裙', '唐代风格的齐胸襦裙，华丽优雅', 1, 499.00, 317, 0, NULL, NULL, NULL, NULL, NULL, NULL, '/upload/products/tangzhi.jpg', NULL, 1, '2025-03-27 11:13:56', '2025-04-28 10:34:36', 0);

-- ----------------------------
-- Table structure for message
-- ----------------------------
DROP TABLE IF EXISTS `message`;
CREATE TABLE `message`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '留言内容',
  `user_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `user_email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户邮箱',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-待审核，1-已通过，2-已拒绝',
  `reply_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '回复内容',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `reply_time` datetime NULL DEFAULT NULL COMMENT '回复时间',
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '留言板' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of message
-- ----------------------------
INSERT INTO `message` VALUES (1, '为什么没有呀', '小红', '213@cs.com', 0, '当然有啦 hei', '2025-03-29 19:39:26', '2025-04-27 13:15:01', '2025-04-26 19:19:49', 1);
INSERT INTO `message` VALUES (2, 'ceshi', '不说', 'test@qq.com', 1, NULL, '2025-04-28 10:41:36', '2025-04-28 10:41:36', NULL, 0);

-- ----------------------------
-- Table structure for news
-- ----------------------------
DROP TABLE IF EXISTS `news`;
CREATE TABLE `news`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '内容',
  `cover_image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '封面图片',
  `author` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '作者',
  `category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '分类',
  `views` int NULL DEFAULT 0 COMMENT '浏览量',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：0-草稿 1-已发布 2-已下架',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_category`(`category` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '资讯表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of news
-- ----------------------------
INSERT INTO `news` VALUES (1, '汉服文化的起源与发展', '# 汉服文化深度解析\n\n## 一、历史沿革：千年服饰的时空之旅\n### 1.1 起源与定型\n- **黄帝始创**：约公元前3000年，黄帝制冕服，上衣玄色（象征天）下裳黄色（象征地），奠定汉服\"交领右衽\"基本形制。\n- **周朝礼制化**：将服饰纳入\"礼治\"体系，形成十二章纹制度（日、月、星辰等图案区分等级）。\n- **汉朝完备**：依《周礼》《礼记》确立冠服制度，汉明帝恢复冕服制度，形成\"上衣下裳+冠冕\"的完整体系。\n\n### 1.2 发展脉络\n| 朝代   | 特色服饰                | 文化背景                     |\n|--------|-------------------------|------------------------------|\n| **秦汉** | 曲裾深衣、直裾袍      | 承袭战国深衣，配绶制度彰显身份 |\n| **魏晋** | 宽衣博带、笼冠        | 玄学盛行，服饰体现飘逸洒脱   |\n| **隋唐** | 齐胸襦裙、圆领袍衫    | 开放包容，法服常服并行       |\n| **宋明** | 褙子、马面裙          | 程朱理学影响，服饰趋简朴     |\n| **清朝** | 中断期（剃发易服政策）| 汉服元素仅存于僧道等特殊群体 |\n\n### 1.3 现代复兴\n- **数据见证**：2023年市场规模144.7亿元，预计2027年突破240亿元。\n- **文化觉醒**：68.7%消费者购买动机为\"弘扬传统文化\"。\n- **改良创新**：交领右衽形制+轻量化面料，既保留传统韵味又适应现代生活。\n\n## 二、服饰密码：形制背后的文化基因\n### 2.1 核心特征\n- **交领右衽**：衣襟向右交叉，体现\"阳在阴之上\"的阴阳观念。\n- **系带工艺**：无纽扣设计，通过腰带/襦裙系带调节松紧。\n- **宽袖飘逸**：袖长\"反诎之及肘\"，行走时\"衣袂飘飘\"彰显气度。\n\n### 2.2 经典款式\n| 类型       | 特点描述                          | 适用场合               |\n|------------|-----------------------------------|------------------------|\n| **直裾**   | 衣摆垂直，简洁儒雅               | 正式礼仪               |\n| **曲裾**   | 衣摆缠绕多层，华丽繁复           | 祭祀/重大典礼          |\n| **齐胸襦裙**| 裙腰系于胸际，显身材修长         | 女子日常/节庆          |\n| **马面裙**  | 对称裙门+精密褶皱，端庄大气       | 明制汉服经典搭配       |\n\n### 2.3 工艺细节\n- **平面裁剪**：适应人体自然形态，强调\"衣人合一\"。\n- **纹样寓意**：梅兰竹菊（四君子）、龙凤（皇家专属）等刺绣。\n- **配饰体系**：步摇、花钗、玉佩、革带等构成完整礼仪装扮。\n\n## 三、文化象征：华夏文明的服饰载体\n### 3.1 民族认同符号\n- **历史记忆**：从《史记》\"黄帝制衣裳\"到二十四史《舆服志》，记载服饰制度演变。\n- **身份标识**：周代\"十二章纹\"制度，不同纹样区分社会等级。\n\n### 3.2 礼仪美学体系\n- **冠服制度**：明代官员梁冠+补服（绣禽兽纹样），形成独特身份标识。\n- **穿着规范**：如\"儒生戴头巾，仆役戴无脚幞头\"的等级区分。\n\n### 3.3 艺术创作源泉\n- **绘画雕塑**：顾恺之《洛神赋图》中宽袖飘举的汉服形象。\n- **现代设计**：汉服元素融入影视服装（如《长安三万里》人物造型）。\n\n## 四、复兴之路：传统与现代的对话\n### 4.1 产业生态\n- **品牌格局**：\"重回汉唐\"\"十三余\"等头部品牌占据超50%市场份额。\n- **跨界合作**：与游戏《原神》联动推出限量款汉服，上线即售罄。\n\n### 4.2 文化争议\n- **形制之争**：山寨商家混搭朝代元素，导致\"伪汉服\"泛滥。\n- **改良尺度**：如何在保留形制内核与满足日常穿着间平衡。\n\n### 4.3 未来展望\n- **标准化建设**：建立汉服形制认证体系，区分传统汉服与改良汉元素服饰。\n- **教育普及**：通过博物馆课程、校园社团推广汉服文化认知。\n- **科技赋能**：3D打印复原传统纹样，数字化技术降低定制成本。\n\n## 结语：衣冠载道，向新而生\n汉服不仅是历史服饰的复刻，更是中华文明基因的现代表达。当年轻人穿着汉服漫步街头，他们接续的是\"黄帝垂衣裳而天下治\"的文明密码，展现的是文化自信的时代风貌。正如《光明日报》所言：\"汉服是历史的，也是未来的。\"这场服饰革命，终将书写传统文化现代转化的新篇章。', NULL, '文化编辑', '文化历史', 28, 1, '2025-03-30 09:33:15', '2025-04-28 10:41:09', 0);
INSERT INTO `news` VALUES (2, '如何挑选适合自己的汉服', '选择合适的汉服需要考虑...', NULL, '搭配顾问', '穿搭指南', 3, 1, '2025-03-30 09:33:15', '2025-03-30 10:08:12', 0);
INSERT INTO `news` VALUES (3, '汉服面料知识详解', '常见的汉服面料包括...', NULL, '制衣师', '制作工艺', 2, 1, '2025-03-30 09:33:15', '2025-03-30 09:50:00', 0);
INSERT INTO `news` VALUES (4, '汉服文化体验馆｜春日汉服咨询会', '【汉服文化体验馆｜春日汉服咨询会】\n\n🌸**汉服款式精选**  \n- **经典必入款**：  \n  🔹**齐胸襦裙**（唐制）：高腰设计显身段，搭配披帛仙气十足，适合春日踏青拍照！  \n  🔹**马面裙套装**（明制）：对称裙门+精密褶皱，端庄大气，日常通勤也能穿。  \n  🔹**直裾深衣**：儒雅简洁，男女皆可，重要场合仪式感拉满。  \n- **新品速递**：  \n  ✨**氅衣**（鹤氅）：浅色衣身+深色缘边，行走带风，侠气值MAX！  \n  ✨**改良半臂**：短款设计可叠穿，夏日清凉又时尚。\n\n🛍️**购买指南**  \n- **新手推荐平台**：  \n  🔸**淘宝/京东**：搜索「汉尚华莲」「钟灵记」等老牌店铺，性价比高。  \n  🔸**汉服荟APP**：正品保障，避雷山寨，500+品牌任选。  \n- **进阶玩家攻略**：  \n  🔹**线下实体店**：试穿体验版型，推荐「重回汉唐」体验店。  \n  🔹**定制服务**：设计师品牌「流烟昔泠」可量身打造，原创不撞款。\n\n💰**价格区间参考**  \n- **学生党福利**：100-300元（兰若庭、池夏等店铺）。  \n- **品质控优选**：300-600元（华兴唐、雪纤梅）。  \n- **高定收藏级**：500-800元（琼华阁、墨香铜臭）。  \n*Tips：关注店铺活动，满减优惠更划算！*\n\n🎉**穿着场景全攻略**  \n- **正式场合**：朝服/公服+革带+玉佩，会议/典礼气场全开。  \n- **日常出街**：窄袖襦裙+绣花鞋，逛街约会轻盈灵动。  \n- **文化体验**：深衣+笄礼冠，沉浸式感受传统礼仪。\n\n📚**文化小知识**  \n汉服不仅是衣服，更是流动的礼仪典籍：  \n- **交领右衽**：象征阴阳调和，护体养生。  \n- **系带工艺**：无扣设计，寓意包容天地。  \n- **纹样寓意**：梅兰竹菊（四君子）、龙凤（皇家专属）。\n\n🌐**汉服复兴浪潮**  \n- **市场规模**：2023年144.7亿，2027年预计破240亿！  \n- **文化共鸣**：68.7%消费者为弘扬传统而购买。  \n- **跨界玩法**：汉服+游戏《原神》联名款上线即售罄！\n\n🎁**春日特惠**  \n即日起至4月30日：  \n1️⃣ 新客下单立减50元，赠汉服配饰礼包！  \n2️⃣ 集赞满20，免费体验汉服妆造一次。  \n3️⃣ 晒图返图可参与「汉服文化传承大使」评选，赢限量汉服周边！\n\n📍**体验馆地址**：XX市XX区文化街汉服文化体验馆  \n⏰**开放时间**：9:00-21:00（需提前预约）  \n\n立即扫码预约，开启你的汉服文化之旅！👇  \n[二维码图片]  \n\n*咨询热线：400-XXX-XXXX*  \n*汉服，穿在身上的文明密码。*', '/upload/news/500219a176394d08a9344666cc33b5ca.jpeg', '小王在', '文化历史', 4, 1, '2025-03-30 11:15:32', '2025-04-27 08:37:24', 0);
INSERT INTO `news` VALUES (5, 'asd ', 'asd asd asd a', '', 'asd ', '穿搭指南', 0, 1, '2025-04-27 13:14:50', '2025-04-27 13:14:52', 1);

-- ----------------------------
-- Table structure for order
-- ----------------------------
DROP TABLE IF EXISTS `order`;
CREATE TABLE `order`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `order_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '订单编号',
  `total_amount` decimal(10, 2) NOT NULL COMMENT '订单总金额',
  `shipping_fee` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '运费',
  `actual_amount` decimal(10, 2) NOT NULL COMMENT '实付金额',
  `shipping_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '收货地址',
  `receiver_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '收货人姓名',
  `receiver_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '收货人电话',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '订单备注',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '订单状态：0-待付款，1-待发货，2-已发货，3-已完成，4-已取消',
  `payment_method` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '支付方式',
  `tracking_number` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '物流单号',
  `express_company` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '快递公司',
  `express_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '快递单号',
  `payment_time` datetime NULL DEFAULT NULL COMMENT '支付时间',
  `shipping_time` datetime NULL DEFAULT NULL COMMENT '发货时间',
  `completion_time` datetime NULL DEFAULT NULL COMMENT '完成时间',
  `cancellation_time` datetime NULL DEFAULT NULL COMMENT '取消时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_order_no`(`order_no` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '订单表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of order
-- ----------------------------
INSERT INTO `order` VALUES (2, 1, '6ce964b416f24bcb', 798.00, 0.00, 798.00, '广东省深圳市南山区科技园南路XX号', '张三', '13800138000', '', 1, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2025-04-04 14:48:55', '2025-04-04 14:48:55', 0);
INSERT INTO `order` VALUES (3, 1, 'af101da6986b4ece', 998.00, 0.00, 998.00, '天津市河西区长安街吉祥社区', '李四', '13300223094', '发顺丰', 1, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2025-04-04 16:17:00', '2025-04-04 16:17:00', 0);

-- ----------------------------
-- Table structure for order_item
-- ----------------------------
DROP TABLE IF EXISTS `order_item`;
CREATE TABLE `order_item`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `product_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '商品名称',
  `product_image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '商品图片',
  `price` decimal(10, 2) NOT NULL COMMENT '商品单价',
  `quantity` int NOT NULL COMMENT '购买数量',
  `subtotal` decimal(10, 2) NOT NULL COMMENT '小计金额',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_order_id`(`order_id` ASC) USING BTREE,
  INDEX `idx_product_id`(`product_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '订单项表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of order_item
-- ----------------------------
INSERT INTO `order_item` VALUES (1, 2, 4, '明制襦裙', '/upload/products/mingzhi.jpg', 299.00, 1, 299.00, '2025-04-04 14:48:55', '2025-04-04 14:48:55', 0);
INSERT INTO `order_item` VALUES (2, 2, 6, '唐制齐胸襦裙', '/upload/products/tangzhi.jpg', 499.00, 1, 499.00, '2025-04-04 14:48:55', '2025-04-04 14:48:55', 0);
INSERT INTO `order_item` VALUES (3, 3, 6, '唐制齐胸襦裙', '/upload/products/tangzhi.jpg', 499.00, 2, 998.00, '2025-04-04 16:17:00', '2025-04-04 16:17:00', 0);

-- ----------------------------
-- Table structure for region
-- ----------------------------
DROP TABLE IF EXISTS `region`;
CREATE TABLE `region`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '地区名称',
  `parent_id` bigint NULL DEFAULT NULL COMMENT '父级ID',
  `level` tinyint NOT NULL COMMENT '级别：1-省，2-市，3-区/县',
  `code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '地区编码',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_parent_id`(`parent_id` ASC) USING BTREE,
  INDEX `idx_level`(`level` ASC) USING BTREE,
  INDEX `idx_code`(`code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 907 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '地区表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of region
-- ----------------------------
INSERT INTO `region` VALUES (1, '北京市', NULL, 1, '110000');
INSERT INTO `region` VALUES (2, '天津市', NULL, 1, '120000');
INSERT INTO `region` VALUES (3, '河北省', NULL, 1, '130000');
INSERT INTO `region` VALUES (4, '山西省', NULL, 1, '140000');
INSERT INTO `region` VALUES (5, '内蒙古自治区', NULL, 1, '150000');
INSERT INTO `region` VALUES (6, '辽宁省', NULL, 1, '210000');
INSERT INTO `region` VALUES (7, '吉林省', NULL, 1, '220000');
INSERT INTO `region` VALUES (8, '黑龙江省', NULL, 1, '230000');
INSERT INTO `region` VALUES (9, '上海市', NULL, 1, '310000');
INSERT INTO `region` VALUES (10, '江苏省', NULL, 1, '320000');
INSERT INTO `region` VALUES (11, '浙江省', NULL, 1, '330000');
INSERT INTO `region` VALUES (12, '安徽省', NULL, 1, '340000');
INSERT INTO `region` VALUES (13, '福建省', NULL, 1, '350000');
INSERT INTO `region` VALUES (14, '江西省', NULL, 1, '360000');
INSERT INTO `region` VALUES (15, '山东省', NULL, 1, '370000');
INSERT INTO `region` VALUES (16, '河南省', NULL, 1, '410000');
INSERT INTO `region` VALUES (17, '湖北省', NULL, 1, '420000');
INSERT INTO `region` VALUES (18, '湖南省', NULL, 1, '430000');
INSERT INTO `region` VALUES (19, '广东省', NULL, 1, '440000');
INSERT INTO `region` VALUES (20, '广西壮族自治区', NULL, 1, '450000');
INSERT INTO `region` VALUES (21, '海南省', NULL, 1, '460000');
INSERT INTO `region` VALUES (22, '重庆市', NULL, 1, '500000');
INSERT INTO `region` VALUES (23, '四川省', NULL, 1, '510000');
INSERT INTO `region` VALUES (24, '贵州省', NULL, 1, '520000');
INSERT INTO `region` VALUES (25, '云南省', NULL, 1, '530000');
INSERT INTO `region` VALUES (26, '西藏自治区', NULL, 1, '540000');
INSERT INTO `region` VALUES (27, '陕西省', NULL, 1, '610000');
INSERT INTO `region` VALUES (28, '甘肃省', NULL, 1, '620000');
INSERT INTO `region` VALUES (29, '青海省', NULL, 1, '630000');
INSERT INTO `region` VALUES (30, '宁夏回族自治区', NULL, 1, '640000');
INSERT INTO `region` VALUES (31, '新疆维吾尔自治区', NULL, 1, '650000');
INSERT INTO `region` VALUES (32, '台湾省', NULL, 1, '710000');
INSERT INTO `region` VALUES (33, '香港特别行政区', NULL, 1, '810000');
INSERT INTO `region` VALUES (34, '澳门特别行政区', NULL, 1, '820000');
INSERT INTO `region` VALUES (35, '东城区', 1, 3, '110101');
INSERT INTO `region` VALUES (36, '西城区', 1, 3, '110102');
INSERT INTO `region` VALUES (37, '朝阳区', 1, 3, '110105');
INSERT INTO `region` VALUES (38, '丰台区', 1, 3, '110106');
INSERT INTO `region` VALUES (39, '石景山区', 1, 3, '110107');
INSERT INTO `region` VALUES (40, '海淀区', 1, 3, '110108');
INSERT INTO `region` VALUES (41, '门头沟区', 1, 3, '110109');
INSERT INTO `region` VALUES (42, '房山区', 1, 3, '110111');
INSERT INTO `region` VALUES (43, '通州区', 1, 3, '110112');
INSERT INTO `region` VALUES (44, '顺义区', 1, 3, '110113');
INSERT INTO `region` VALUES (45, '昌平区', 1, 3, '110114');
INSERT INTO `region` VALUES (46, '大兴区', 1, 3, '110115');
INSERT INTO `region` VALUES (47, '怀柔区', 1, 3, '110116');
INSERT INTO `region` VALUES (48, '平谷区', 1, 3, '110117');
INSERT INTO `region` VALUES (49, '密云区', 1, 3, '110118');
INSERT INTO `region` VALUES (50, '延庆区', 1, 3, '110119');
INSERT INTO `region` VALUES (51, '和平区', 2, 3, '120101');
INSERT INTO `region` VALUES (52, '河东区', 2, 3, '120102');
INSERT INTO `region` VALUES (53, '河西区', 2, 3, '120103');
INSERT INTO `region` VALUES (54, '南开区', 2, 3, '120104');
INSERT INTO `region` VALUES (55, '河北区', 2, 3, '120105');
INSERT INTO `region` VALUES (56, '红桥区', 2, 3, '120106');
INSERT INTO `region` VALUES (57, '东丽区', 2, 3, '120110');
INSERT INTO `region` VALUES (58, '西青区', 2, 3, '120111');
INSERT INTO `region` VALUES (59, '津南区', 2, 3, '120112');
INSERT INTO `region` VALUES (60, '北辰区', 2, 3, '120113');
INSERT INTO `region` VALUES (61, '武清区', 2, 3, '120114');
INSERT INTO `region` VALUES (62, '宝坻区', 2, 3, '120115');
INSERT INTO `region` VALUES (63, '滨海新区', 2, 3, '120116');
INSERT INTO `region` VALUES (64, '宁河区', 2, 3, '120117');
INSERT INTO `region` VALUES (65, '静海区', 2, 3, '120118');
INSERT INTO `region` VALUES (66, '蓟州区', 2, 3, '120119');
INSERT INTO `region` VALUES (67, '石家庄市', 3, 2, '130100');
INSERT INTO `region` VALUES (68, '唐山市', 3, 2, '130200');
INSERT INTO `region` VALUES (69, '秦皇岛市', 3, 2, '130300');
INSERT INTO `region` VALUES (70, '邯郸市', 3, 2, '130400');
INSERT INTO `region` VALUES (71, '邢台市', 3, 2, '130500');
INSERT INTO `region` VALUES (72, '保定市', 3, 2, '130600');
INSERT INTO `region` VALUES (73, '张家口市', 3, 2, '130700');
INSERT INTO `region` VALUES (74, '承德市', 3, 2, '130800');
INSERT INTO `region` VALUES (75, '沧州市', 3, 2, '130900');
INSERT INTO `region` VALUES (76, '廊坊市', 3, 2, '131000');
INSERT INTO `region` VALUES (77, '衡水市', 3, 2, '131100');
INSERT INTO `region` VALUES (78, '长安区', 67, 3, '130102');
INSERT INTO `region` VALUES (79, '桥西区', 67, 3, '130104');
INSERT INTO `region` VALUES (80, '新华区', 67, 3, '130105');
INSERT INTO `region` VALUES (81, '井陉矿区', 67, 3, '130107');
INSERT INTO `region` VALUES (82, '裕华区', 67, 3, '130108');
INSERT INTO `region` VALUES (83, '藁城区', 67, 3, '130109');
INSERT INTO `region` VALUES (84, '鹿泉区', 67, 3, '130110');
INSERT INTO `region` VALUES (85, '栾城区', 67, 3, '130111');
INSERT INTO `region` VALUES (86, '井陉县', 67, 3, '130121');
INSERT INTO `region` VALUES (87, '正定县', 67, 3, '130123');
INSERT INTO `region` VALUES (88, '行唐县', 67, 3, '130125');
INSERT INTO `region` VALUES (89, '灵寿县', 67, 3, '130126');
INSERT INTO `region` VALUES (90, '高邑县', 67, 3, '130127');
INSERT INTO `region` VALUES (91, '深泽县', 67, 3, '130128');
INSERT INTO `region` VALUES (92, '赞皇县', 67, 3, '130129');
INSERT INTO `region` VALUES (93, '无极县', 67, 3, '130130');
INSERT INTO `region` VALUES (94, '平山县', 67, 3, '130131');
INSERT INTO `region` VALUES (95, '元氏县', 67, 3, '130132');
INSERT INTO `region` VALUES (96, '赵县', 67, 3, '130133');
INSERT INTO `region` VALUES (97, '辛集市', 67, 3, '130181');
INSERT INTO `region` VALUES (98, '晋州市', 67, 3, '130183');
INSERT INTO `region` VALUES (99, '新乐市', 67, 3, '130184');
INSERT INTO `region` VALUES (100, '黄浦区', 9, 3, '310101');
INSERT INTO `region` VALUES (101, '徐汇区', 9, 3, '310104');
INSERT INTO `region` VALUES (102, '长宁区', 9, 3, '310105');
INSERT INTO `region` VALUES (103, '静安区', 9, 3, '310106');
INSERT INTO `region` VALUES (104, '普陀区', 9, 3, '310107');
INSERT INTO `region` VALUES (105, '虹口区', 9, 3, '310109');
INSERT INTO `region` VALUES (106, '杨浦区', 9, 3, '310110');
INSERT INTO `region` VALUES (107, '闵行区', 9, 3, '310112');
INSERT INTO `region` VALUES (108, '宝山区', 9, 3, '310113');
INSERT INTO `region` VALUES (109, '嘉定区', 9, 3, '310114');
INSERT INTO `region` VALUES (110, '浦东新区', 9, 3, '310115');
INSERT INTO `region` VALUES (111, '金山区', 9, 3, '310116');
INSERT INTO `region` VALUES (112, '松江区', 9, 3, '310117');
INSERT INTO `region` VALUES (113, '青浦区', 9, 3, '310118');
INSERT INTO `region` VALUES (114, '奉贤区', 9, 3, '310120');
INSERT INTO `region` VALUES (115, '崇明区', 9, 3, '310151');
INSERT INTO `region` VALUES (116, '万州区', 22, 3, '500101');
INSERT INTO `region` VALUES (117, '涪陵区', 22, 3, '500102');
INSERT INTO `region` VALUES (118, '渝中区', 22, 3, '500103');
INSERT INTO `region` VALUES (119, '大渡口区', 22, 3, '500104');
INSERT INTO `region` VALUES (120, '江北区', 22, 3, '500105');
INSERT INTO `region` VALUES (121, '沙坪坝区', 22, 3, '500106');
INSERT INTO `region` VALUES (122, '九龙坡区', 22, 3, '500107');
INSERT INTO `region` VALUES (123, '南岸区', 22, 3, '500108');
INSERT INTO `region` VALUES (124, '北碚区', 22, 3, '500109');
INSERT INTO `region` VALUES (125, '綦江区', 22, 3, '500110');
INSERT INTO `region` VALUES (126, '大足区', 22, 3, '500111');
INSERT INTO `region` VALUES (127, '渝北区', 22, 3, '500112');
INSERT INTO `region` VALUES (128, '巴南区', 22, 3, '500113');
INSERT INTO `region` VALUES (129, '黔江区', 22, 3, '500114');
INSERT INTO `region` VALUES (130, '长寿区', 22, 3, '500115');
INSERT INTO `region` VALUES (131, '江津区', 22, 3, '500116');
INSERT INTO `region` VALUES (132, '合川区', 22, 3, '500117');
INSERT INTO `region` VALUES (133, '永川区', 22, 3, '500118');
INSERT INTO `region` VALUES (134, '南川区', 22, 3, '500119');
INSERT INTO `region` VALUES (135, '璧山区', 22, 3, '500120');
INSERT INTO `region` VALUES (136, '铜梁区', 22, 3, '500151');
INSERT INTO `region` VALUES (137, '潼南区', 22, 3, '500152');
INSERT INTO `region` VALUES (138, '荣昌区', 22, 3, '500153');
INSERT INTO `region` VALUES (139, '开州区', 22, 3, '500154');
INSERT INTO `region` VALUES (140, '梁平区', 22, 3, '500155');
INSERT INTO `region` VALUES (141, '武隆区', 22, 3, '500156');
INSERT INTO `region` VALUES (142, '南京市', 10, 2, '320100');
INSERT INTO `region` VALUES (143, '无锡市', 10, 2, '320200');
INSERT INTO `region` VALUES (144, '徐州市', 10, 2, '320300');
INSERT INTO `region` VALUES (145, '常州市', 10, 2, '320400');
INSERT INTO `region` VALUES (146, '苏州市', 10, 2, '320500');
INSERT INTO `region` VALUES (147, '南通市', 10, 2, '320600');
INSERT INTO `region` VALUES (148, '连云港市', 10, 2, '320700');
INSERT INTO `region` VALUES (149, '淮安市', 10, 2, '320800');
INSERT INTO `region` VALUES (150, '盐城市', 10, 2, '320900');
INSERT INTO `region` VALUES (151, '扬州市', 10, 2, '321000');
INSERT INTO `region` VALUES (152, '镇江市', 10, 2, '321100');
INSERT INTO `region` VALUES (153, '泰州市', 10, 2, '321200');
INSERT INTO `region` VALUES (154, '宿迁市', 10, 2, '321300');
INSERT INTO `region` VALUES (155, '玄武区', 142, 3, '320102');
INSERT INTO `region` VALUES (156, '秦淮区', 142, 3, '320104');
INSERT INTO `region` VALUES (157, '建邺区', 142, 3, '320105');
INSERT INTO `region` VALUES (158, '鼓楼区', 142, 3, '320106');
INSERT INTO `region` VALUES (159, '浦口区', 142, 3, '320111');
INSERT INTO `region` VALUES (160, '栖霞区', 142, 3, '320113');
INSERT INTO `region` VALUES (161, '雨花台区', 142, 3, '320114');
INSERT INTO `region` VALUES (162, '江宁区', 142, 3, '320115');
INSERT INTO `region` VALUES (163, '六合区', 142, 3, '320116');
INSERT INTO `region` VALUES (164, '溧水区', 142, 3, '320117');
INSERT INTO `region` VALUES (165, '高淳区', 142, 3, '320118');
INSERT INTO `region` VALUES (166, '杭州市', 11, 2, '330100');
INSERT INTO `region` VALUES (167, '宁波市', 11, 2, '330200');
INSERT INTO `region` VALUES (168, '温州市', 11, 2, '330300');
INSERT INTO `region` VALUES (169, '嘉兴市', 11, 2, '330400');
INSERT INTO `region` VALUES (170, '湖州市', 11, 2, '330500');
INSERT INTO `region` VALUES (171, '绍兴市', 11, 2, '330600');
INSERT INTO `region` VALUES (172, '金华市', 11, 2, '330700');
INSERT INTO `region` VALUES (173, '衢州市', 11, 2, '330800');
INSERT INTO `region` VALUES (174, '舟山市', 11, 2, '330900');
INSERT INTO `region` VALUES (175, '台州市', 11, 2, '331000');
INSERT INTO `region` VALUES (176, '丽水市', 11, 2, '331100');
INSERT INTO `region` VALUES (177, '上城区', 166, 3, '330102');
INSERT INTO `region` VALUES (178, '拱墅区', 166, 3, '330105');
INSERT INTO `region` VALUES (179, '西湖区', 166, 3, '330106');
INSERT INTO `region` VALUES (180, '滨江区', 166, 3, '330108');
INSERT INTO `region` VALUES (181, '萧山区', 166, 3, '330109');
INSERT INTO `region` VALUES (182, '余杭区', 166, 3, '330110');
INSERT INTO `region` VALUES (183, '富阳区', 166, 3, '330111');
INSERT INTO `region` VALUES (184, '临安区', 166, 3, '330112');
INSERT INTO `region` VALUES (185, '临平区', 166, 3, '330113');
INSERT INTO `region` VALUES (186, '钱塘区', 166, 3, '330114');
INSERT INTO `region` VALUES (187, '桐庐县', 166, 3, '330122');
INSERT INTO `region` VALUES (188, '淳安县', 166, 3, '330127');
INSERT INTO `region` VALUES (189, '建德市', 166, 3, '330182');
INSERT INTO `region` VALUES (190, '广州市', 19, 2, '440100');
INSERT INTO `region` VALUES (191, '韶关市', 19, 2, '440200');
INSERT INTO `region` VALUES (192, '深圳市', 19, 2, '440300');
INSERT INTO `region` VALUES (193, '珠海市', 19, 2, '440400');
INSERT INTO `region` VALUES (194, '汕头市', 19, 2, '440500');
INSERT INTO `region` VALUES (195, '佛山市', 19, 2, '440600');
INSERT INTO `region` VALUES (196, '江门市', 19, 2, '440700');
INSERT INTO `region` VALUES (197, '湛江市', 19, 2, '440800');
INSERT INTO `region` VALUES (198, '茂名市', 19, 2, '440900');
INSERT INTO `region` VALUES (199, '肇庆市', 19, 2, '441200');
INSERT INTO `region` VALUES (200, '惠州市', 19, 2, '441300');
INSERT INTO `region` VALUES (201, '梅州市', 19, 2, '441400');
INSERT INTO `region` VALUES (202, '汕尾市', 19, 2, '441500');
INSERT INTO `region` VALUES (203, '河源市', 19, 2, '441600');
INSERT INTO `region` VALUES (204, '阳江市', 19, 2, '441700');
INSERT INTO `region` VALUES (205, '清远市', 19, 2, '441800');
INSERT INTO `region` VALUES (206, '东莞市', 19, 2, '441900');
INSERT INTO `region` VALUES (207, '中山市', 19, 2, '442000');
INSERT INTO `region` VALUES (208, '潮州市', 19, 2, '445100');
INSERT INTO `region` VALUES (209, '揭阳市', 19, 2, '445200');
INSERT INTO `region` VALUES (210, '云浮市', 19, 2, '445300');
INSERT INTO `region` VALUES (211, '荔湾区', 190, 3, '440103');
INSERT INTO `region` VALUES (212, '越秀区', 190, 3, '440104');
INSERT INTO `region` VALUES (213, '海珠区', 190, 3, '440105');
INSERT INTO `region` VALUES (214, '天河区', 190, 3, '440106');
INSERT INTO `region` VALUES (215, '白云区', 190, 3, '440111');
INSERT INTO `region` VALUES (216, '黄埔区', 190, 3, '440112');
INSERT INTO `region` VALUES (217, '番禺区', 190, 3, '440113');
INSERT INTO `region` VALUES (218, '花都区', 190, 3, '440114');
INSERT INTO `region` VALUES (219, '南沙区', 190, 3, '440115');
INSERT INTO `region` VALUES (220, '从化区', 190, 3, '440117');
INSERT INTO `region` VALUES (221, '增城区', 190, 3, '440118');
INSERT INTO `region` VALUES (222, '罗湖区', 192, 3, '440303');
INSERT INTO `region` VALUES (223, '福田区', 192, 3, '440304');
INSERT INTO `region` VALUES (224, '南山区', 192, 3, '440305');
INSERT INTO `region` VALUES (225, '宝安区', 192, 3, '440306');
INSERT INTO `region` VALUES (226, '龙岗区', 192, 3, '440307');
INSERT INTO `region` VALUES (227, '盐田区', 192, 3, '440308');
INSERT INTO `region` VALUES (228, '龙华区', 192, 3, '440309');
INSERT INTO `region` VALUES (229, '坪山区', 192, 3, '440310');
INSERT INTO `region` VALUES (230, '光明区', 192, 3, '440311');
INSERT INTO `region` VALUES (231, '济南市', 15, 2, '370100');
INSERT INTO `region` VALUES (232, '青岛市', 15, 2, '370200');
INSERT INTO `region` VALUES (233, '淄博市', 15, 2, '370300');
INSERT INTO `region` VALUES (234, '枣庄市', 15, 2, '370400');
INSERT INTO `region` VALUES (235, '东营市', 15, 2, '370500');
INSERT INTO `region` VALUES (236, '烟台市', 15, 2, '370600');
INSERT INTO `region` VALUES (237, '潍坊市', 15, 2, '370700');
INSERT INTO `region` VALUES (238, '济宁市', 15, 2, '370800');
INSERT INTO `region` VALUES (239, '泰安市', 15, 2, '370900');
INSERT INTO `region` VALUES (240, '威海市', 15, 2, '371000');
INSERT INTO `region` VALUES (241, '日照市', 15, 2, '371100');
INSERT INTO `region` VALUES (242, '临沂市', 15, 2, '371300');
INSERT INTO `region` VALUES (243, '德州市', 15, 2, '371400');
INSERT INTO `region` VALUES (244, '聊城市', 15, 2, '371500');
INSERT INTO `region` VALUES (245, '滨州市', 15, 2, '371600');
INSERT INTO `region` VALUES (246, '菏泽市', 15, 2, '371700');
INSERT INTO `region` VALUES (247, '历下区', 231, 3, '370102');
INSERT INTO `region` VALUES (248, '市中区', 231, 3, '370103');
INSERT INTO `region` VALUES (249, '槐荫区', 231, 3, '370104');
INSERT INTO `region` VALUES (250, '天桥区', 231, 3, '370105');
INSERT INTO `region` VALUES (251, '历城区', 231, 3, '370112');
INSERT INTO `region` VALUES (252, '长清区', 231, 3, '370113');
INSERT INTO `region` VALUES (253, '章丘区', 231, 3, '370114');
INSERT INTO `region` VALUES (254, '济阳区', 231, 3, '370115');
INSERT INTO `region` VALUES (255, '莱芜区', 231, 3, '370116');
INSERT INTO `region` VALUES (256, '钢城区', 231, 3, '370117');
INSERT INTO `region` VALUES (257, '平阴县', 231, 3, '370124');
INSERT INTO `region` VALUES (258, '商河县', 231, 3, '370126');
INSERT INTO `region` VALUES (259, '市南区', 232, 3, '370202');
INSERT INTO `region` VALUES (260, '市北区', 232, 3, '370203');
INSERT INTO `region` VALUES (261, '黄岛区', 232, 3, '370211');
INSERT INTO `region` VALUES (262, '崂山区', 232, 3, '370212');
INSERT INTO `region` VALUES (263, '李沧区', 232, 3, '370213');
INSERT INTO `region` VALUES (264, '城阳区', 232, 3, '370214');
INSERT INTO `region` VALUES (265, '即墨区', 232, 3, '370215');
INSERT INTO `region` VALUES (266, '胶州市', 232, 3, '370281');
INSERT INTO `region` VALUES (267, '平度市', 232, 3, '370283');
INSERT INTO `region` VALUES (268, '莱西市', 232, 3, '370285');
INSERT INTO `region` VALUES (269, '成都市', 23, 2, '510100');
INSERT INTO `region` VALUES (270, '自贡市', 23, 2, '510300');
INSERT INTO `region` VALUES (271, '攀枝花市', 23, 2, '510400');
INSERT INTO `region` VALUES (272, '泸州市', 23, 2, '510500');
INSERT INTO `region` VALUES (273, '德阳市', 23, 2, '510600');
INSERT INTO `region` VALUES (274, '绵阳市', 23, 2, '510700');
INSERT INTO `region` VALUES (275, '广元市', 23, 2, '510800');
INSERT INTO `region` VALUES (276, '遂宁市', 23, 2, '510900');
INSERT INTO `region` VALUES (277, '内江市', 23, 2, '511000');
INSERT INTO `region` VALUES (278, '乐山市', 23, 2, '511100');
INSERT INTO `region` VALUES (279, '南充市', 23, 2, '511300');
INSERT INTO `region` VALUES (280, '眉山市', 23, 2, '511400');
INSERT INTO `region` VALUES (281, '宜宾市', 23, 2, '511500');
INSERT INTO `region` VALUES (282, '广安市', 23, 2, '511600');
INSERT INTO `region` VALUES (283, '达州市', 23, 2, '511700');
INSERT INTO `region` VALUES (284, '雅安市', 23, 2, '511800');
INSERT INTO `region` VALUES (285, '巴中市', 23, 2, '511900');
INSERT INTO `region` VALUES (286, '资阳市', 23, 2, '512000');
INSERT INTO `region` VALUES (287, '阿坝藏族羌族自治州', 23, 2, '513200');
INSERT INTO `region` VALUES (288, '甘孜藏族自治州', 23, 2, '513300');
INSERT INTO `region` VALUES (289, '凉山彝族自治州', 23, 2, '513400');
INSERT INTO `region` VALUES (290, '锦江区', 269, 3, '510104');
INSERT INTO `region` VALUES (291, '青羊区', 269, 3, '510105');
INSERT INTO `region` VALUES (292, '金牛区', 269, 3, '510106');
INSERT INTO `region` VALUES (293, '武侯区', 269, 3, '510107');
INSERT INTO `region` VALUES (294, '成华区', 269, 3, '510108');
INSERT INTO `region` VALUES (295, '龙泉驿区', 269, 3, '510112');
INSERT INTO `region` VALUES (296, '青白江区', 269, 3, '510113');
INSERT INTO `region` VALUES (297, '新都区', 269, 3, '510114');
INSERT INTO `region` VALUES (298, '温江区', 269, 3, '510115');
INSERT INTO `region` VALUES (299, '双流区', 269, 3, '510116');
INSERT INTO `region` VALUES (300, '郫都区', 269, 3, '510117');
INSERT INTO `region` VALUES (301, '新津区', 269, 3, '510118');
INSERT INTO `region` VALUES (302, '金堂县', 269, 3, '510121');
INSERT INTO `region` VALUES (303, '大邑县', 269, 3, '510129');
INSERT INTO `region` VALUES (304, '蒲江县', 269, 3, '510131');
INSERT INTO `region` VALUES (305, '都江堰市', 269, 3, '510181');
INSERT INTO `region` VALUES (306, '彭州市', 269, 3, '510182');
INSERT INTO `region` VALUES (307, '邛崃市', 269, 3, '510183');
INSERT INTO `region` VALUES (308, '崇州市', 269, 3, '510184');
INSERT INTO `region` VALUES (309, '简阳市', 269, 3, '510185');
INSERT INTO `region` VALUES (310, '武汉市', 17, 2, '420100');
INSERT INTO `region` VALUES (311, '黄石市', 17, 2, '420200');
INSERT INTO `region` VALUES (312, '十堰市', 17, 2, '420300');
INSERT INTO `region` VALUES (313, '宜昌市', 17, 2, '420500');
INSERT INTO `region` VALUES (314, '襄阳市', 17, 2, '420600');
INSERT INTO `region` VALUES (315, '鄂州市', 17, 2, '420700');
INSERT INTO `region` VALUES (316, '荆门市', 17, 2, '420800');
INSERT INTO `region` VALUES (317, '孝感市', 17, 2, '420900');
INSERT INTO `region` VALUES (318, '荆州市', 17, 2, '421000');
INSERT INTO `region` VALUES (319, '黄冈市', 17, 2, '421100');
INSERT INTO `region` VALUES (320, '咸宁市', 17, 2, '421200');
INSERT INTO `region` VALUES (321, '随州市', 17, 2, '421300');
INSERT INTO `region` VALUES (322, '恩施土家族苗族自治州', 17, 2, '422800');
INSERT INTO `region` VALUES (323, '仙桃市', 17, 2, '429004');
INSERT INTO `region` VALUES (324, '潜江市', 17, 2, '429005');
INSERT INTO `region` VALUES (325, '天门市', 17, 2, '429006');
INSERT INTO `region` VALUES (326, '神农架林区', 17, 2, '429021');
INSERT INTO `region` VALUES (327, '江岸区', 310, 3, '420102');
INSERT INTO `region` VALUES (328, '江汉区', 310, 3, '420103');
INSERT INTO `region` VALUES (329, '硚口区', 310, 3, '420104');
INSERT INTO `region` VALUES (330, '汉阳区', 310, 3, '420105');
INSERT INTO `region` VALUES (331, '武昌区', 310, 3, '420106');
INSERT INTO `region` VALUES (332, '青山区', 310, 3, '420107');
INSERT INTO `region` VALUES (333, '洪山区', 310, 3, '420111');
INSERT INTO `region` VALUES (334, '东西湖区', 310, 3, '420112');
INSERT INTO `region` VALUES (335, '汉南区', 310, 3, '420113');
INSERT INTO `region` VALUES (336, '蔡甸区', 310, 3, '420114');
INSERT INTO `region` VALUES (337, '江夏区', 310, 3, '420115');
INSERT INTO `region` VALUES (338, '黄陂区', 310, 3, '420116');
INSERT INTO `region` VALUES (339, '新洲区', 310, 3, '420117');
INSERT INTO `region` VALUES (340, '西安市', 27, 2, '610100');
INSERT INTO `region` VALUES (341, '铜川市', 27, 2, '610200');
INSERT INTO `region` VALUES (342, '宝鸡市', 27, 2, '610300');
INSERT INTO `region` VALUES (343, '咸阳市', 27, 2, '610400');
INSERT INTO `region` VALUES (344, '渭南市', 27, 2, '610500');
INSERT INTO `region` VALUES (345, '延安市', 27, 2, '610600');
INSERT INTO `region` VALUES (346, '汉中市', 27, 2, '610700');
INSERT INTO `region` VALUES (347, '榆林市', 27, 2, '610800');
INSERT INTO `region` VALUES (348, '安康市', 27, 2, '610900');
INSERT INTO `region` VALUES (349, '商洛市', 27, 2, '611000');
INSERT INTO `region` VALUES (350, '新城区', 340, 3, '610102');
INSERT INTO `region` VALUES (351, '碑林区', 340, 3, '610103');
INSERT INTO `region` VALUES (352, '莲湖区', 340, 3, '610104');
INSERT INTO `region` VALUES (353, '灞桥区', 340, 3, '610111');
INSERT INTO `region` VALUES (354, '未央区', 340, 3, '610112');
INSERT INTO `region` VALUES (355, '雁塔区', 340, 3, '610113');
INSERT INTO `region` VALUES (356, '阎良区', 340, 3, '610114');
INSERT INTO `region` VALUES (357, '临潼区', 340, 3, '610115');
INSERT INTO `region` VALUES (358, '长安区', 340, 3, '610116');
INSERT INTO `region` VALUES (359, '高陵区', 340, 3, '610117');
INSERT INTO `region` VALUES (360, '鄠邑区', 340, 3, '610118');
INSERT INTO `region` VALUES (361, '蓝田县', 340, 3, '610122');
INSERT INTO `region` VALUES (362, '周至县', 340, 3, '610124');
INSERT INTO `region` VALUES (363, '成都市', 6, 2, '510100');
INSERT INTO `region` VALUES (364, '自贡市', 6, 2, '510300');
INSERT INTO `region` VALUES (365, '攀枝花市', 6, 2, '510400');
INSERT INTO `region` VALUES (366, '泸州市', 6, 2, '510500');
INSERT INTO `region` VALUES (367, '德阳市', 6, 2, '510600');
INSERT INTO `region` VALUES (368, '绵阳市', 6, 2, '510700');
INSERT INTO `region` VALUES (369, '广元市', 6, 2, '510800');
INSERT INTO `region` VALUES (370, '遂宁市', 6, 2, '510900');
INSERT INTO `region` VALUES (371, '内江市', 6, 2, '511000');
INSERT INTO `region` VALUES (372, '乐山市', 6, 2, '511100');
INSERT INTO `region` VALUES (373, '南充市', 6, 2, '511300');
INSERT INTO `region` VALUES (374, '眉山市', 6, 2, '511400');
INSERT INTO `region` VALUES (375, '宜宾市', 6, 2, '511500');
INSERT INTO `region` VALUES (376, '广安市', 6, 2, '511600');
INSERT INTO `region` VALUES (377, '达州市', 6, 2, '511700');
INSERT INTO `region` VALUES (378, '雅安市', 6, 2, '511800');
INSERT INTO `region` VALUES (379, '巴中市', 6, 2, '511900');
INSERT INTO `region` VALUES (380, '资阳市', 6, 2, '512000');
INSERT INTO `region` VALUES (381, '阿坝藏族羌族自治州', 6, 2, '513200');
INSERT INTO `region` VALUES (382, '甘孜藏族自治州', 6, 2, '513300');
INSERT INTO `region` VALUES (383, '凉山彝族自治州', 6, 2, '513400');
INSERT INTO `region` VALUES (384, '东城区', 1, 2, '110101');
INSERT INTO `region` VALUES (385, '西城区', 1, 2, '110102');
INSERT INTO `region` VALUES (386, '朝阳区', 1, 2, '110105');
INSERT INTO `region` VALUES (387, '丰台区', 1, 2, '110106');
INSERT INTO `region` VALUES (388, '石景山区', 1, 2, '110107');
INSERT INTO `region` VALUES (389, '海淀区', 1, 2, '110108');
INSERT INTO `region` VALUES (390, '门头沟区', 1, 2, '110109');
INSERT INTO `region` VALUES (391, '房山区', 1, 2, '110111');
INSERT INTO `region` VALUES (392, '通州区', 1, 2, '110112');
INSERT INTO `region` VALUES (393, '顺义区', 1, 2, '110113');
INSERT INTO `region` VALUES (394, '昌平区', 1, 2, '110114');
INSERT INTO `region` VALUES (395, '大兴区', 1, 2, '110115');
INSERT INTO `region` VALUES (396, '怀柔区', 1, 2, '110116');
INSERT INTO `region` VALUES (397, '平谷区', 1, 2, '110117');
INSERT INTO `region` VALUES (398, '密云区', 1, 2, '110118');
INSERT INTO `region` VALUES (399, '延庆区', 1, 2, '110119');
INSERT INTO `region` VALUES (400, '和平区', 2, 2, '120101');
INSERT INTO `region` VALUES (401, '河东区', 2, 2, '120102');
INSERT INTO `region` VALUES (402, '河西区', 2, 2, '120103');
INSERT INTO `region` VALUES (403, '南开区', 2, 2, '120104');
INSERT INTO `region` VALUES (404, '河北区', 2, 2, '120105');
INSERT INTO `region` VALUES (405, '红桥区', 2, 2, '120106');
INSERT INTO `region` VALUES (406, '东丽区', 2, 2, '120110');
INSERT INTO `region` VALUES (407, '西青区', 2, 2, '120111');
INSERT INTO `region` VALUES (408, '津南区', 2, 2, '120112');
INSERT INTO `region` VALUES (409, '北辰区', 2, 2, '120113');
INSERT INTO `region` VALUES (410, '武清区', 2, 2, '120114');
INSERT INTO `region` VALUES (411, '宝坻区', 2, 2, '120115');
INSERT INTO `region` VALUES (412, '滨海新区', 2, 2, '120116');
INSERT INTO `region` VALUES (413, '宁河区', 2, 2, '120117');
INSERT INTO `region` VALUES (414, '静海区', 2, 2, '120118');
INSERT INTO `region` VALUES (415, '蓟州区', 2, 2, '120119');
INSERT INTO `region` VALUES (416, '黄浦区', 9, 2, '310101');
INSERT INTO `region` VALUES (417, '徐汇区', 9, 2, '310104');
INSERT INTO `region` VALUES (418, '长宁区', 9, 2, '310105');
INSERT INTO `region` VALUES (419, '静安区', 9, 2, '310106');
INSERT INTO `region` VALUES (420, '普陀区', 9, 2, '310107');
INSERT INTO `region` VALUES (421, '虹口区', 9, 2, '310109');
INSERT INTO `region` VALUES (422, '杨浦区', 9, 2, '310110');
INSERT INTO `region` VALUES (423, '闵行区', 9, 2, '310112');
INSERT INTO `region` VALUES (424, '宝山区', 9, 2, '310113');
INSERT INTO `region` VALUES (425, '嘉定区', 9, 2, '310114');
INSERT INTO `region` VALUES (426, '浦东新区', 9, 2, '310115');
INSERT INTO `region` VALUES (427, '金山区', 9, 2, '310116');
INSERT INTO `region` VALUES (428, '松江区', 9, 2, '310117');
INSERT INTO `region` VALUES (429, '青浦区', 9, 2, '310118');
INSERT INTO `region` VALUES (430, '奉贤区', 9, 2, '310120');
INSERT INTO `region` VALUES (431, '崇明区', 9, 2, '310151');
INSERT INTO `region` VALUES (432, '万州区', 22, 2, '500101');
INSERT INTO `region` VALUES (433, '涪陵区', 22, 2, '500102');
INSERT INTO `region` VALUES (434, '渝中区', 22, 2, '500103');
INSERT INTO `region` VALUES (435, '大渡口区', 22, 2, '500104');
INSERT INTO `region` VALUES (436, '江北区', 22, 2, '500105');
INSERT INTO `region` VALUES (437, '沙坪坝区', 22, 2, '500106');
INSERT INTO `region` VALUES (438, '九龙坡区', 22, 2, '500107');
INSERT INTO `region` VALUES (439, '南岸区', 22, 2, '500108');
INSERT INTO `region` VALUES (440, '北碚区', 22, 2, '500109');
INSERT INTO `region` VALUES (441, '綦江区', 22, 2, '500110');
INSERT INTO `region` VALUES (442, '大足区', 22, 2, '500111');
INSERT INTO `region` VALUES (443, '渝北区', 22, 2, '500112');
INSERT INTO `region` VALUES (444, '巴南区', 22, 2, '500113');
INSERT INTO `region` VALUES (445, '黔江区', 22, 2, '500114');
INSERT INTO `region` VALUES (446, '长寿区', 22, 2, '500115');
INSERT INTO `region` VALUES (447, '江津区', 22, 2, '500116');
INSERT INTO `region` VALUES (448, '合川区', 22, 2, '500117');
INSERT INTO `region` VALUES (449, '永川区', 22, 2, '500118');
INSERT INTO `region` VALUES (450, '南川区', 22, 2, '500119');
INSERT INTO `region` VALUES (451, '璧山区', 22, 2, '500120');
INSERT INTO `region` VALUES (452, '铜梁区', 22, 2, '500151');
INSERT INTO `region` VALUES (453, '潼南区', 22, 2, '500152');
INSERT INTO `region` VALUES (454, '荣昌区', 22, 2, '500153');
INSERT INTO `region` VALUES (455, '开州区', 22, 2, '500154');
INSERT INTO `region` VALUES (456, '梁平区', 22, 2, '500155');
INSERT INTO `region` VALUES (457, '武隆区', 22, 2, '500156');
INSERT INTO `region` VALUES (458, '石家庄市', 3, 2, '130100');
INSERT INTO `region` VALUES (459, '唐山市', 3, 2, '130200');
INSERT INTO `region` VALUES (460, '秦皇岛市', 3, 2, '130300');
INSERT INTO `region` VALUES (461, '邯郸市', 3, 2, '130400');
INSERT INTO `region` VALUES (462, '邢台市', 3, 2, '130500');
INSERT INTO `region` VALUES (463, '保定市', 3, 2, '130600');
INSERT INTO `region` VALUES (464, '张家口市', 3, 2, '130700');
INSERT INTO `region` VALUES (465, '承德市', 3, 2, '130800');
INSERT INTO `region` VALUES (466, '沧州市', 3, 2, '130900');
INSERT INTO `region` VALUES (467, '廊坊市', 3, 2, '131000');
INSERT INTO `region` VALUES (468, '衡水市', 3, 2, '131100');
INSERT INTO `region` VALUES (469, '太原市', 4, 2, '140100');
INSERT INTO `region` VALUES (470, '大同市', 4, 2, '140200');
INSERT INTO `region` VALUES (471, '阳泉市', 4, 2, '140300');
INSERT INTO `region` VALUES (472, '长治市', 4, 2, '140400');
INSERT INTO `region` VALUES (473, '晋城市', 4, 2, '140500');
INSERT INTO `region` VALUES (474, '朔州市', 4, 2, '140600');
INSERT INTO `region` VALUES (475, '晋中市', 4, 2, '140700');
INSERT INTO `region` VALUES (476, '运城市', 4, 2, '140800');
INSERT INTO `region` VALUES (477, '忻州市', 4, 2, '140900');
INSERT INTO `region` VALUES (478, '临汾市', 4, 2, '141000');
INSERT INTO `region` VALUES (479, '吕梁市', 4, 2, '141100');
INSERT INTO `region` VALUES (480, '呼和浩特市', 5, 2, '150100');
INSERT INTO `region` VALUES (481, '包头市', 5, 2, '150200');
INSERT INTO `region` VALUES (482, '乌海市', 5, 2, '150300');
INSERT INTO `region` VALUES (483, '赤峰市', 5, 2, '150400');
INSERT INTO `region` VALUES (484, '通辽市', 5, 2, '150500');
INSERT INTO `region` VALUES (485, '鄂尔多斯市', 5, 2, '150600');
INSERT INTO `region` VALUES (486, '呼伦贝尔市', 5, 2, '150700');
INSERT INTO `region` VALUES (487, '巴彦淖尔市', 5, 2, '150800');
INSERT INTO `region` VALUES (488, '乌兰察布市', 5, 2, '150900');
INSERT INTO `region` VALUES (489, '兴安盟', 5, 2, '152200');
INSERT INTO `region` VALUES (490, '锡林郭勒盟', 5, 2, '152500');
INSERT INTO `region` VALUES (491, '阿拉善盟', 5, 2, '152900');
INSERT INTO `region` VALUES (492, '沈阳市', 6, 2, '210100');
INSERT INTO `region` VALUES (493, '大连市', 6, 2, '210200');
INSERT INTO `region` VALUES (494, '鞍山市', 6, 2, '210300');
INSERT INTO `region` VALUES (495, '抚顺市', 6, 2, '210400');
INSERT INTO `region` VALUES (496, '本溪市', 6, 2, '210500');
INSERT INTO `region` VALUES (497, '丹东市', 6, 2, '210600');
INSERT INTO `region` VALUES (498, '锦州市', 6, 2, '210700');
INSERT INTO `region` VALUES (499, '营口市', 6, 2, '210800');
INSERT INTO `region` VALUES (500, '阜新市', 6, 2, '210900');
INSERT INTO `region` VALUES (501, '辽阳市', 6, 2, '211000');
INSERT INTO `region` VALUES (502, '盘锦市', 6, 2, '211100');
INSERT INTO `region` VALUES (503, '铁岭市', 6, 2, '211200');
INSERT INTO `region` VALUES (504, '朝阳市', 6, 2, '211300');
INSERT INTO `region` VALUES (505, '葫芦岛市', 6, 2, '211400');
INSERT INTO `region` VALUES (506, '长春市', 7, 2, '220100');
INSERT INTO `region` VALUES (507, '吉林市', 7, 2, '220200');
INSERT INTO `region` VALUES (508, '四平市', 7, 2, '220300');
INSERT INTO `region` VALUES (509, '辽源市', 7, 2, '220400');
INSERT INTO `region` VALUES (510, '通化市', 7, 2, '220500');
INSERT INTO `region` VALUES (511, '白山市', 7, 2, '220600');
INSERT INTO `region` VALUES (512, '松原市', 7, 2, '220700');
INSERT INTO `region` VALUES (513, '白城市', 7, 2, '220800');
INSERT INTO `region` VALUES (514, '延边朝鲜族自治州', 7, 2, '222400');
INSERT INTO `region` VALUES (515, '哈尔滨市', 8, 2, '230100');
INSERT INTO `region` VALUES (516, '齐齐哈尔市', 8, 2, '230200');
INSERT INTO `region` VALUES (517, '鸡西市', 8, 2, '230300');
INSERT INTO `region` VALUES (518, '鹤岗市', 8, 2, '230400');
INSERT INTO `region` VALUES (519, '双鸭山市', 8, 2, '230500');
INSERT INTO `region` VALUES (520, '大庆市', 8, 2, '230600');
INSERT INTO `region` VALUES (521, '伊春市', 8, 2, '230700');
INSERT INTO `region` VALUES (522, '佳木斯市', 8, 2, '230800');
INSERT INTO `region` VALUES (523, '七台河市', 8, 2, '230900');
INSERT INTO `region` VALUES (524, '牡丹江市', 8, 2, '231000');
INSERT INTO `region` VALUES (525, '黑河市', 8, 2, '231100');
INSERT INTO `region` VALUES (526, '绥化市', 8, 2, '231200');
INSERT INTO `region` VALUES (527, '大兴安岭地区', 8, 2, '232700');
INSERT INTO `region` VALUES (528, '南京市', 10, 2, '320100');
INSERT INTO `region` VALUES (529, '无锡市', 10, 2, '320200');
INSERT INTO `region` VALUES (530, '徐州市', 10, 2, '320300');
INSERT INTO `region` VALUES (531, '常州市', 10, 2, '320400');
INSERT INTO `region` VALUES (532, '苏州市', 10, 2, '320500');
INSERT INTO `region` VALUES (533, '南通市', 10, 2, '320600');
INSERT INTO `region` VALUES (534, '连云港市', 10, 2, '320700');
INSERT INTO `region` VALUES (535, '淮安市', 10, 2, '320800');
INSERT INTO `region` VALUES (536, '盐城市', 10, 2, '320900');
INSERT INTO `region` VALUES (537, '扬州市', 10, 2, '321000');
INSERT INTO `region` VALUES (538, '镇江市', 10, 2, '321100');
INSERT INTO `region` VALUES (539, '泰州市', 10, 2, '321200');
INSERT INTO `region` VALUES (540, '宿迁市', 10, 2, '321300');
INSERT INTO `region` VALUES (541, '杭州市', 11, 2, '330100');
INSERT INTO `region` VALUES (542, '宁波市', 11, 2, '330200');
INSERT INTO `region` VALUES (543, '温州市', 11, 2, '330300');
INSERT INTO `region` VALUES (544, '嘉兴市', 11, 2, '330400');
INSERT INTO `region` VALUES (545, '湖州市', 11, 2, '330500');
INSERT INTO `region` VALUES (546, '绍兴市', 11, 2, '330600');
INSERT INTO `region` VALUES (547, '金华市', 11, 2, '330700');
INSERT INTO `region` VALUES (548, '衢州市', 11, 2, '330800');
INSERT INTO `region` VALUES (549, '舟山市', 11, 2, '330900');
INSERT INTO `region` VALUES (550, '台州市', 11, 2, '331000');
INSERT INTO `region` VALUES (551, '丽水市', 11, 2, '331100');
INSERT INTO `region` VALUES (552, '合肥市', 12, 2, '340100');
INSERT INTO `region` VALUES (553, '芜湖市', 12, 2, '340200');
INSERT INTO `region` VALUES (554, '蚌埠市', 12, 2, '340300');
INSERT INTO `region` VALUES (555, '淮南市', 12, 2, '340400');
INSERT INTO `region` VALUES (556, '马鞍山市', 12, 2, '340500');
INSERT INTO `region` VALUES (557, '淮北市', 12, 2, '340600');
INSERT INTO `region` VALUES (558, '铜陵市', 12, 2, '340700');
INSERT INTO `region` VALUES (559, '安庆市', 12, 2, '340800');
INSERT INTO `region` VALUES (560, '黄山市', 12, 2, '341000');
INSERT INTO `region` VALUES (561, '滁州市', 12, 2, '341100');
INSERT INTO `region` VALUES (562, '阜阳市', 12, 2, '341200');
INSERT INTO `region` VALUES (563, '宿州市', 12, 2, '341300');
INSERT INTO `region` VALUES (564, '六安市', 12, 2, '341500');
INSERT INTO `region` VALUES (565, '亳州市', 12, 2, '341600');
INSERT INTO `region` VALUES (566, '池州市', 12, 2, '341700');
INSERT INTO `region` VALUES (567, '宣城市', 12, 2, '341800');
INSERT INTO `region` VALUES (568, '福州市', 13, 2, '350100');
INSERT INTO `region` VALUES (569, '厦门市', 13, 2, '350200');
INSERT INTO `region` VALUES (570, '莆田市', 13, 2, '350300');
INSERT INTO `region` VALUES (571, '三明市', 13, 2, '350400');
INSERT INTO `region` VALUES (572, '泉州市', 13, 2, '350500');
INSERT INTO `region` VALUES (573, '漳州市', 13, 2, '350600');
INSERT INTO `region` VALUES (574, '南平市', 13, 2, '350700');
INSERT INTO `region` VALUES (575, '龙岩市', 13, 2, '350800');
INSERT INTO `region` VALUES (576, '宁德市', 13, 2, '350900');
INSERT INTO `region` VALUES (577, '南昌市', 14, 2, '360100');
INSERT INTO `region` VALUES (578, '景德镇市', 14, 2, '360200');
INSERT INTO `region` VALUES (579, '萍乡市', 14, 2, '360300');
INSERT INTO `region` VALUES (580, '九江市', 14, 2, '360400');
INSERT INTO `region` VALUES (581, '新余市', 14, 2, '360500');
INSERT INTO `region` VALUES (582, '鹰潭市', 14, 2, '360600');
INSERT INTO `region` VALUES (583, '赣州市', 14, 2, '360700');
INSERT INTO `region` VALUES (584, '吉安市', 14, 2, '360800');
INSERT INTO `region` VALUES (585, '宜春市', 14, 2, '360900');
INSERT INTO `region` VALUES (586, '抚州市', 14, 2, '361000');
INSERT INTO `region` VALUES (587, '上饶市', 14, 2, '361100');
INSERT INTO `region` VALUES (588, '济南市', 15, 2, '370100');
INSERT INTO `region` VALUES (589, '青岛市', 15, 2, '370200');
INSERT INTO `region` VALUES (590, '淄博市', 15, 2, '370300');
INSERT INTO `region` VALUES (591, '枣庄市', 15, 2, '370400');
INSERT INTO `region` VALUES (592, '东营市', 15, 2, '370500');
INSERT INTO `region` VALUES (593, '烟台市', 15, 2, '370600');
INSERT INTO `region` VALUES (594, '潍坊市', 15, 2, '370700');
INSERT INTO `region` VALUES (595, '济宁市', 15, 2, '370800');
INSERT INTO `region` VALUES (596, '泰安市', 15, 2, '370900');
INSERT INTO `region` VALUES (597, '威海市', 15, 2, '371000');
INSERT INTO `region` VALUES (598, '日照市', 15, 2, '371100');
INSERT INTO `region` VALUES (599, '临沂市', 15, 2, '371300');
INSERT INTO `region` VALUES (600, '德州市', 15, 2, '371400');
INSERT INTO `region` VALUES (601, '聊城市', 15, 2, '371500');
INSERT INTO `region` VALUES (602, '滨州市', 15, 2, '371600');
INSERT INTO `region` VALUES (603, '菏泽市', 15, 2, '371700');
INSERT INTO `region` VALUES (604, '郑州市', 16, 2, '410100');
INSERT INTO `region` VALUES (605, '开封市', 16, 2, '410200');
INSERT INTO `region` VALUES (606, '洛阳市', 16, 2, '410300');
INSERT INTO `region` VALUES (607, '平顶山市', 16, 2, '410400');
INSERT INTO `region` VALUES (608, '安阳市', 16, 2, '410500');
INSERT INTO `region` VALUES (609, '鹤壁市', 16, 2, '410600');
INSERT INTO `region` VALUES (610, '新乡市', 16, 2, '410700');
INSERT INTO `region` VALUES (611, '焦作市', 16, 2, '410800');
INSERT INTO `region` VALUES (612, '濮阳市', 16, 2, '410900');
INSERT INTO `region` VALUES (613, '许昌市', 16, 2, '411000');
INSERT INTO `region` VALUES (614, '漯河市', 16, 2, '411100');
INSERT INTO `region` VALUES (615, '三门峡市', 16, 2, '411200');
INSERT INTO `region` VALUES (616, '南阳市', 16, 2, '411300');
INSERT INTO `region` VALUES (617, '商丘市', 16, 2, '411400');
INSERT INTO `region` VALUES (618, '信阳市', 16, 2, '411500');
INSERT INTO `region` VALUES (619, '周口市', 16, 2, '411600');
INSERT INTO `region` VALUES (620, '驻马店市', 16, 2, '411700');
INSERT INTO `region` VALUES (621, '济源市', 16, 2, '419001');
INSERT INTO `region` VALUES (622, '武汉市', 17, 2, '420100');
INSERT INTO `region` VALUES (623, '黄石市', 17, 2, '420200');
INSERT INTO `region` VALUES (624, '十堰市', 17, 2, '420300');
INSERT INTO `region` VALUES (625, '宜昌市', 17, 2, '420500');
INSERT INTO `region` VALUES (626, '襄阳市', 17, 2, '420600');
INSERT INTO `region` VALUES (627, '鄂州市', 17, 2, '420700');
INSERT INTO `region` VALUES (628, '荆门市', 17, 2, '420800');
INSERT INTO `region` VALUES (629, '孝感市', 17, 2, '420900');
INSERT INTO `region` VALUES (630, '荆州市', 17, 2, '421000');
INSERT INTO `region` VALUES (631, '黄冈市', 17, 2, '421100');
INSERT INTO `region` VALUES (632, '咸宁市', 17, 2, '421200');
INSERT INTO `region` VALUES (633, '随州市', 17, 2, '421300');
INSERT INTO `region` VALUES (634, '恩施土家族苗族自治州', 17, 2, '422800');
INSERT INTO `region` VALUES (635, '仙桃市', 17, 2, '429004');
INSERT INTO `region` VALUES (636, '潜江市', 17, 2, '429005');
INSERT INTO `region` VALUES (637, '天门市', 17, 2, '429006');
INSERT INTO `region` VALUES (638, '神农架林区', 17, 2, '429021');
INSERT INTO `region` VALUES (639, '长沙市', 18, 2, '430100');
INSERT INTO `region` VALUES (640, '株洲市', 18, 2, '430200');
INSERT INTO `region` VALUES (641, '湘潭市', 18, 2, '430300');
INSERT INTO `region` VALUES (642, '衡阳市', 18, 2, '430400');
INSERT INTO `region` VALUES (643, '邵阳市', 18, 2, '430500');
INSERT INTO `region` VALUES (644, '岳阳市', 18, 2, '430600');
INSERT INTO `region` VALUES (645, '常德市', 18, 2, '430700');
INSERT INTO `region` VALUES (646, '张家界市', 18, 2, '430800');
INSERT INTO `region` VALUES (647, '益阳市', 18, 2, '430900');
INSERT INTO `region` VALUES (648, '郴州市', 18, 2, '431000');
INSERT INTO `region` VALUES (649, '永州市', 18, 2, '431100');
INSERT INTO `region` VALUES (650, '怀化市', 18, 2, '431200');
INSERT INTO `region` VALUES (651, '娄底市', 18, 2, '431300');
INSERT INTO `region` VALUES (652, '湘西土家族苗族自治州', 18, 2, '433100');
INSERT INTO `region` VALUES (653, '广州市', 19, 2, '440100');
INSERT INTO `region` VALUES (654, '韶关市', 19, 2, '440200');
INSERT INTO `region` VALUES (655, '深圳市', 19, 2, '440300');
INSERT INTO `region` VALUES (656, '珠海市', 19, 2, '440400');
INSERT INTO `region` VALUES (657, '汕头市', 19, 2, '440500');
INSERT INTO `region` VALUES (658, '佛山市', 19, 2, '440600');
INSERT INTO `region` VALUES (659, '江门市', 19, 2, '440700');
INSERT INTO `region` VALUES (660, '湛江市', 19, 2, '440800');
INSERT INTO `region` VALUES (661, '茂名市', 19, 2, '440900');
INSERT INTO `region` VALUES (662, '肇庆市', 19, 2, '441200');
INSERT INTO `region` VALUES (663, '惠州市', 19, 2, '441300');
INSERT INTO `region` VALUES (664, '梅州市', 19, 2, '441400');
INSERT INTO `region` VALUES (665, '汕尾市', 19, 2, '441500');
INSERT INTO `region` VALUES (666, '河源市', 19, 2, '441600');
INSERT INTO `region` VALUES (667, '阳江市', 19, 2, '441700');
INSERT INTO `region` VALUES (668, '清远市', 19, 2, '441800');
INSERT INTO `region` VALUES (669, '东莞市', 19, 2, '441900');
INSERT INTO `region` VALUES (670, '中山市', 19, 2, '442000');
INSERT INTO `region` VALUES (671, '潮州市', 19, 2, '445100');
INSERT INTO `region` VALUES (672, '揭阳市', 19, 2, '445200');
INSERT INTO `region` VALUES (673, '云浮市', 19, 2, '445300');
INSERT INTO `region` VALUES (674, '南宁市', 20, 2, '450100');
INSERT INTO `region` VALUES (675, '柳州市', 20, 2, '450200');
INSERT INTO `region` VALUES (676, '桂林市', 20, 2, '450300');
INSERT INTO `region` VALUES (677, '梧州市', 20, 2, '450400');
INSERT INTO `region` VALUES (678, '北海市', 20, 2, '450500');
INSERT INTO `region` VALUES (679, '防城港市', 20, 2, '450600');
INSERT INTO `region` VALUES (680, '钦州市', 20, 2, '450700');
INSERT INTO `region` VALUES (681, '贵港市', 20, 2, '450800');
INSERT INTO `region` VALUES (682, '玉林市', 20, 2, '450900');
INSERT INTO `region` VALUES (683, '百色市', 20, 2, '451000');
INSERT INTO `region` VALUES (684, '贺州市', 20, 2, '451100');
INSERT INTO `region` VALUES (685, '河池市', 20, 2, '451200');
INSERT INTO `region` VALUES (686, '来宾市', 20, 2, '451300');
INSERT INTO `region` VALUES (687, '崇左市', 20, 2, '451400');
INSERT INTO `region` VALUES (688, '海口市', 21, 2, '460100');
INSERT INTO `region` VALUES (689, '三亚市', 21, 2, '460200');
INSERT INTO `region` VALUES (690, '三沙市', 21, 2, '460300');
INSERT INTO `region` VALUES (691, '儋州市', 21, 2, '460400');
INSERT INTO `region` VALUES (692, '五指山市', 21, 2, '469001');
INSERT INTO `region` VALUES (693, '琼海市', 21, 2, '469002');
INSERT INTO `region` VALUES (694, '文昌市', 21, 2, '469005');
INSERT INTO `region` VALUES (695, '万宁市', 21, 2, '469006');
INSERT INTO `region` VALUES (696, '东方市', 21, 2, '469007');
INSERT INTO `region` VALUES (697, '定安县', 21, 2, '469021');
INSERT INTO `region` VALUES (698, '屯昌县', 21, 2, '469022');
INSERT INTO `region` VALUES (699, '澄迈县', 21, 2, '469023');
INSERT INTO `region` VALUES (700, '临高县', 21, 2, '469024');
INSERT INTO `region` VALUES (701, '白沙黎族自治县', 21, 2, '469025');
INSERT INTO `region` VALUES (702, '昌江黎族自治县', 21, 2, '469026');
INSERT INTO `region` VALUES (703, '乐东黎族自治县', 21, 2, '469027');
INSERT INTO `region` VALUES (704, '陵水黎族自治县', 21, 2, '469028');
INSERT INTO `region` VALUES (705, '保亭黎族苗族自治县', 21, 2, '469029');
INSERT INTO `region` VALUES (706, '琼中黎族苗族自治县', 21, 2, '469030');
INSERT INTO `region` VALUES (707, '成都市', 23, 2, '510100');
INSERT INTO `region` VALUES (708, '自贡市', 23, 2, '510300');
INSERT INTO `region` VALUES (709, '攀枝花市', 23, 2, '510400');
INSERT INTO `region` VALUES (710, '泸州市', 23, 2, '510500');
INSERT INTO `region` VALUES (711, '德阳市', 23, 2, '510600');
INSERT INTO `region` VALUES (712, '绵阳市', 23, 2, '510700');
INSERT INTO `region` VALUES (713, '广元市', 23, 2, '510800');
INSERT INTO `region` VALUES (714, '遂宁市', 23, 2, '510900');
INSERT INTO `region` VALUES (715, '内江市', 23, 2, '511000');
INSERT INTO `region` VALUES (716, '乐山市', 23, 2, '511100');
INSERT INTO `region` VALUES (717, '南充市', 23, 2, '511300');
INSERT INTO `region` VALUES (718, '眉山市', 23, 2, '511400');
INSERT INTO `region` VALUES (719, '宜宾市', 23, 2, '511500');
INSERT INTO `region` VALUES (720, '广安市', 23, 2, '511600');
INSERT INTO `region` VALUES (721, '达州市', 23, 2, '511700');
INSERT INTO `region` VALUES (722, '雅安市', 23, 2, '511800');
INSERT INTO `region` VALUES (723, '巴中市', 23, 2, '511900');
INSERT INTO `region` VALUES (724, '资阳市', 23, 2, '512000');
INSERT INTO `region` VALUES (725, '阿坝藏族羌族自治州', 23, 2, '513200');
INSERT INTO `region` VALUES (726, '甘孜藏族自治州', 23, 2, '513300');
INSERT INTO `region` VALUES (727, '凉山彝族自治州', 23, 2, '513400');
INSERT INTO `region` VALUES (728, '贵阳市', 24, 2, '520100');
INSERT INTO `region` VALUES (729, '六盘水市', 24, 2, '520200');
INSERT INTO `region` VALUES (730, '遵义市', 24, 2, '520300');
INSERT INTO `region` VALUES (731, '安顺市', 24, 2, '520400');
INSERT INTO `region` VALUES (732, '毕节市', 24, 2, '520500');
INSERT INTO `region` VALUES (733, '铜仁市', 24, 2, '520600');
INSERT INTO `region` VALUES (734, '黔西南布依族苗族自治州', 24, 2, '522300');
INSERT INTO `region` VALUES (735, '黔东南苗族侗族自治州', 24, 2, '522600');
INSERT INTO `region` VALUES (736, '黔南布依族苗族自治州', 24, 2, '522700');
INSERT INTO `region` VALUES (737, '昆明市', 25, 2, '530100');
INSERT INTO `region` VALUES (738, '曲靖市', 25, 2, '530300');
INSERT INTO `region` VALUES (739, '玉溪市', 25, 2, '530400');
INSERT INTO `region` VALUES (740, '保山市', 25, 2, '530500');
INSERT INTO `region` VALUES (741, '昭通市', 25, 2, '530600');
INSERT INTO `region` VALUES (742, '丽江市', 25, 2, '530700');
INSERT INTO `region` VALUES (743, '普洱市', 25, 2, '530800');
INSERT INTO `region` VALUES (744, '临沧市', 25, 2, '530900');
INSERT INTO `region` VALUES (745, '楚雄彝族自治州', 25, 2, '532300');
INSERT INTO `region` VALUES (746, '红河哈尼族彝族自治州', 25, 2, '532500');
INSERT INTO `region` VALUES (747, '文山壮族苗族自治州', 25, 2, '532600');
INSERT INTO `region` VALUES (748, '西双版纳傣族自治州', 25, 2, '532800');
INSERT INTO `region` VALUES (749, '大理白族自治州', 25, 2, '532900');
INSERT INTO `region` VALUES (750, '德宏傣族景颇族自治州', 25, 2, '533100');
INSERT INTO `region` VALUES (751, '怒江傈僳族自治州', 25, 2, '533300');
INSERT INTO `region` VALUES (752, '迪庆藏族自治州', 25, 2, '533400');
INSERT INTO `region` VALUES (753, '拉萨市', 26, 2, '540100');
INSERT INTO `region` VALUES (754, '日喀则市', 26, 2, '540200');
INSERT INTO `region` VALUES (755, '昌都市', 26, 2, '540300');
INSERT INTO `region` VALUES (756, '林芝市', 26, 2, '540400');
INSERT INTO `region` VALUES (757, '山南市', 26, 2, '540500');
INSERT INTO `region` VALUES (758, '那曲市', 26, 2, '540600');
INSERT INTO `region` VALUES (759, '阿里地区', 26, 2, '542500');
INSERT INTO `region` VALUES (760, '西安市', 27, 2, '610100');
INSERT INTO `region` VALUES (761, '铜川市', 27, 2, '610200');
INSERT INTO `region` VALUES (762, '宝鸡市', 27, 2, '610300');
INSERT INTO `region` VALUES (763, '咸阳市', 27, 2, '610400');
INSERT INTO `region` VALUES (764, '渭南市', 27, 2, '610500');
INSERT INTO `region` VALUES (765, '延安市', 27, 2, '610600');
INSERT INTO `region` VALUES (766, '汉中市', 27, 2, '610700');
INSERT INTO `region` VALUES (767, '榆林市', 27, 2, '610800');
INSERT INTO `region` VALUES (768, '安康市', 27, 2, '610900');
INSERT INTO `region` VALUES (769, '商洛市', 27, 2, '611000');
INSERT INTO `region` VALUES (770, '兰州市', 28, 2, '620100');
INSERT INTO `region` VALUES (771, '嘉峪关市', 28, 2, '620200');
INSERT INTO `region` VALUES (772, '金昌市', 28, 2, '620300');
INSERT INTO `region` VALUES (773, '白银市', 28, 2, '620400');
INSERT INTO `region` VALUES (774, '天水市', 28, 2, '620500');
INSERT INTO `region` VALUES (775, '武威市', 28, 2, '620600');
INSERT INTO `region` VALUES (776, '张掖市', 28, 2, '620700');
INSERT INTO `region` VALUES (777, '平凉市', 28, 2, '620800');
INSERT INTO `region` VALUES (778, '酒泉市', 28, 2, '620900');
INSERT INTO `region` VALUES (779, '庆阳市', 28, 2, '621000');
INSERT INTO `region` VALUES (780, '定西市', 28, 2, '621100');
INSERT INTO `region` VALUES (781, '陇南市', 28, 2, '621200');
INSERT INTO `region` VALUES (782, '临夏回族自治州', 28, 2, '622900');
INSERT INTO `region` VALUES (783, '甘南藏族自治州', 28, 2, '623000');
INSERT INTO `region` VALUES (784, '西宁市', 29, 2, '630100');
INSERT INTO `region` VALUES (785, '海东市', 29, 2, '630200');
INSERT INTO `region` VALUES (786, '海北藏族自治州', 29, 2, '632200');
INSERT INTO `region` VALUES (787, '黄南藏族自治州', 29, 2, '632300');
INSERT INTO `region` VALUES (788, '海南藏族自治州', 29, 2, '632500');
INSERT INTO `region` VALUES (789, '果洛藏族自治州', 29, 2, '632600');
INSERT INTO `region` VALUES (790, '玉树藏族自治州', 29, 2, '632700');
INSERT INTO `region` VALUES (791, '海西蒙古族藏族自治州', 29, 2, '632800');
INSERT INTO `region` VALUES (792, '银川市', 30, 2, '640100');
INSERT INTO `region` VALUES (793, '石嘴山市', 30, 2, '640200');
INSERT INTO `region` VALUES (794, '吴忠市', 30, 2, '640300');
INSERT INTO `region` VALUES (795, '固原市', 30, 2, '640400');
INSERT INTO `region` VALUES (796, '中卫市', 30, 2, '640500');
INSERT INTO `region` VALUES (797, '乌鲁木齐市', 31, 2, '650100');
INSERT INTO `region` VALUES (798, '克拉玛依市', 31, 2, '650200');
INSERT INTO `region` VALUES (799, '吐鲁番市', 31, 2, '650400');
INSERT INTO `region` VALUES (800, '哈密市', 31, 2, '650500');
INSERT INTO `region` VALUES (801, '昌吉回族自治州', 31, 2, '652300');
INSERT INTO `region` VALUES (802, '博尔塔拉蒙古自治州', 31, 2, '652700');
INSERT INTO `region` VALUES (803, '巴音郭楞蒙古自治州', 31, 2, '652800');
INSERT INTO `region` VALUES (804, '阿克苏地区', 31, 2, '652900');
INSERT INTO `region` VALUES (805, '克孜勒苏柯尔克孜自治州', 31, 2, '653000');
INSERT INTO `region` VALUES (806, '喀什地区', 31, 2, '653100');
INSERT INTO `region` VALUES (807, '和田地区', 31, 2, '653200');
INSERT INTO `region` VALUES (808, '伊犁哈萨克自治州', 31, 2, '654000');
INSERT INTO `region` VALUES (809, '塔城地区', 31, 2, '654200');
INSERT INTO `region` VALUES (810, '阿勒泰地区', 31, 2, '654300');
INSERT INTO `region` VALUES (811, '石河子市', 31, 2, '659001');
INSERT INTO `region` VALUES (812, '阿拉尔市', 31, 2, '659002');
INSERT INTO `region` VALUES (813, '图木舒克市', 31, 2, '659003');
INSERT INTO `region` VALUES (814, '五家渠市', 31, 2, '659004');
INSERT INTO `region` VALUES (815, '北屯市', 31, 2, '659005');
INSERT INTO `region` VALUES (816, '铁门关市', 31, 2, '659006');
INSERT INTO `region` VALUES (817, '双河市', 31, 2, '659007');
INSERT INTO `region` VALUES (818, '可克达拉市', 31, 2, '659008');
INSERT INTO `region` VALUES (819, '昆玉市', 31, 2, '659009');
INSERT INTO `region` VALUES (820, '胡杨河市', 31, 2, '659010');
INSERT INTO `region` VALUES (821, '东城区', 1, 3, '110101');
INSERT INTO `region` VALUES (822, '西城区', 1, 3, '110102');
INSERT INTO `region` VALUES (823, '朝阳区', 1, 3, '110105');
INSERT INTO `region` VALUES (824, '丰台区', 1, 3, '110106');
INSERT INTO `region` VALUES (825, '石景山区', 1, 3, '110107');
INSERT INTO `region` VALUES (826, '海淀区', 1, 3, '110108');
INSERT INTO `region` VALUES (827, '门头沟区', 1, 3, '110109');
INSERT INTO `region` VALUES (828, '房山区', 1, 3, '110111');
INSERT INTO `region` VALUES (829, '通州区', 1, 3, '110112');
INSERT INTO `region` VALUES (830, '顺义区', 1, 3, '110113');
INSERT INTO `region` VALUES (831, '昌平区', 1, 3, '110114');
INSERT INTO `region` VALUES (832, '大兴区', 1, 3, '110115');
INSERT INTO `region` VALUES (833, '怀柔区', 1, 3, '110116');
INSERT INTO `region` VALUES (834, '平谷区', 1, 3, '110117');
INSERT INTO `region` VALUES (835, '密云区', 1, 3, '110118');
INSERT INTO `region` VALUES (836, '延庆区', 1, 3, '110119');
INSERT INTO `region` VALUES (837, '和平区', 2, 3, '120101');
INSERT INTO `region` VALUES (838, '河东区', 2, 3, '120102');
INSERT INTO `region` VALUES (839, '河西区', 2, 3, '120103');
INSERT INTO `region` VALUES (840, '南开区', 2, 3, '120104');
INSERT INTO `region` VALUES (841, '河北区', 2, 3, '120105');
INSERT INTO `region` VALUES (842, '红桥区', 2, 3, '120106');
INSERT INTO `region` VALUES (843, '东丽区', 2, 3, '120110');
INSERT INTO `region` VALUES (844, '西青区', 2, 3, '120111');
INSERT INTO `region` VALUES (845, '津南区', 2, 3, '120112');
INSERT INTO `region` VALUES (846, '北辰区', 2, 3, '120113');
INSERT INTO `region` VALUES (847, '武清区', 2, 3, '120114');
INSERT INTO `region` VALUES (848, '宝坻区', 2, 3, '120115');
INSERT INTO `region` VALUES (849, '滨海新区', 2, 3, '120116');
INSERT INTO `region` VALUES (850, '宁河区', 2, 3, '120117');
INSERT INTO `region` VALUES (851, '静海区', 2, 3, '120118');
INSERT INTO `region` VALUES (852, '蓟州区', 2, 3, '120119');
INSERT INTO `region` VALUES (853, '黄浦区', 3, 3, '310101');
INSERT INTO `region` VALUES (854, '徐汇区', 3, 3, '310104');
INSERT INTO `region` VALUES (855, '长宁区', 3, 3, '310105');
INSERT INTO `region` VALUES (856, '静安区', 3, 3, '310106');
INSERT INTO `region` VALUES (857, '普陀区', 3, 3, '310107');
INSERT INTO `region` VALUES (858, '虹口区', 3, 3, '310109');
INSERT INTO `region` VALUES (859, '杨浦区', 3, 3, '310110');
INSERT INTO `region` VALUES (860, '闵行区', 3, 3, '310112');
INSERT INTO `region` VALUES (861, '宝山区', 3, 3, '310113');
INSERT INTO `region` VALUES (862, '嘉定区', 3, 3, '310114');
INSERT INTO `region` VALUES (863, '浦东新区', 3, 3, '310115');
INSERT INTO `region` VALUES (864, '金山区', 3, 3, '310116');
INSERT INTO `region` VALUES (865, '松江区', 3, 3, '310117');
INSERT INTO `region` VALUES (866, '青浦区', 3, 3, '310118');
INSERT INTO `region` VALUES (867, '奉贤区', 3, 3, '310120');
INSERT INTO `region` VALUES (868, '崇明区', 3, 3, '310151');
INSERT INTO `region` VALUES (869, '万州区', 4, 3, '500101');
INSERT INTO `region` VALUES (870, '涪陵区', 4, 3, '500102');
INSERT INTO `region` VALUES (871, '渝中区', 4, 3, '500103');
INSERT INTO `region` VALUES (872, '大渡口区', 4, 3, '500104');
INSERT INTO `region` VALUES (873, '江北区', 4, 3, '500105');
INSERT INTO `region` VALUES (874, '沙坪坝区', 4, 3, '500106');
INSERT INTO `region` VALUES (875, '九龙坡区', 4, 3, '500107');
INSERT INTO `region` VALUES (876, '南岸区', 4, 3, '500108');
INSERT INTO `region` VALUES (877, '北碚区', 4, 3, '500109');
INSERT INTO `region` VALUES (878, '綦江区', 4, 3, '500110');
INSERT INTO `region` VALUES (879, '大足区', 4, 3, '500111');
INSERT INTO `region` VALUES (880, '渝北区', 4, 3, '500112');
INSERT INTO `region` VALUES (881, '巴南区', 4, 3, '500113');
INSERT INTO `region` VALUES (882, '黔江区', 4, 3, '500114');
INSERT INTO `region` VALUES (883, '长寿区', 4, 3, '500115');
INSERT INTO `region` VALUES (884, '江津区', 4, 3, '500116');
INSERT INTO `region` VALUES (885, '合川区', 4, 3, '500117');
INSERT INTO `region` VALUES (886, '永川区', 4, 3, '500118');
INSERT INTO `region` VALUES (887, '南川区', 4, 3, '500119');
INSERT INTO `region` VALUES (888, '璧山区', 4, 3, '500120');
INSERT INTO `region` VALUES (889, '铜梁区', 4, 3, '500151');
INSERT INTO `region` VALUES (890, '潼南区', 4, 3, '500152');
INSERT INTO `region` VALUES (891, '荣昌区', 4, 3, '500153');
INSERT INTO `region` VALUES (892, '开州区', 4, 3, '500154');
INSERT INTO `region` VALUES (893, '梁平区', 4, 3, '500155');
INSERT INTO `region` VALUES (894, '武隆区', 4, 3, '500156');
INSERT INTO `region` VALUES (895, '城口县', 4, 3, '500229');
INSERT INTO `region` VALUES (896, '丰都县', 4, 3, '500230');
INSERT INTO `region` VALUES (897, '垫江县', 4, 3, '500231');
INSERT INTO `region` VALUES (898, '忠县', 4, 3, '500233');
INSERT INTO `region` VALUES (899, '云阳县', 4, 3, '500235');
INSERT INTO `region` VALUES (900, '奉节县', 4, 3, '500236');
INSERT INTO `region` VALUES (901, '巫山县', 4, 3, '500237');
INSERT INTO `region` VALUES (902, '巫溪县', 4, 3, '500238');
INSERT INTO `region` VALUES (903, '石柱土家族自治县', 4, 3, '500240');
INSERT INTO `region` VALUES (904, '秀山土家族苗族自治县', 4, 3, '500241');
INSERT INTO `region` VALUES (905, '酉阳土家族苗族自治县', 4, 3, '500242');
INSERT INTO `region` VALUES (906, '彭水苗族土家族自治县', 4, 3, '500243');

-- ----------------------------
-- Table structure for shopping_cart
-- ----------------------------
DROP TABLE IF EXISTS `shopping_cart`;
CREATE TABLE `shopping_cart`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `quantity` int NOT NULL DEFAULT 1 COMMENT '数量',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_product`(`user_id` ASC, `product_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '购物车表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of shopping_cart
-- ----------------------------

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '昵称',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '手机号',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像',
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'user' COMMENT '角色',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_username`(`username` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'admin', 'admin123', '系统管理员', 'admin@example.com', '13800138000', NULL, 'admin', '2025-03-26 21:52:55', '2025-03-26 21:52:55', 0);
INSERT INTO `user` VALUES (5, 'test1', '123456', '测试', NULL, '18923019201', NULL, 'user', '2025-04-07 13:42:24', '2025-04-07 13:42:24', 0);
INSERT INTO `user` VALUES (6, 'user23', 'admin123', '阿松大', '', '', NULL, 'user', '2025-04-27 13:04:17', '2025-04-27 13:04:19', 1);
INSERT INTO `user` VALUES (7, 'user222', 'admin123', NULL, NULL, NULL, NULL, 'user', '2025-04-27 14:03:13', '2025-04-27 14:03:13', 0);

-- ----------------------------
-- Table structure for user_like
-- ----------------------------
DROP TABLE IF EXISTS `user_like`;
CREATE TABLE `user_like`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `target_id` bigint NOT NULL COMMENT '目标ID',
  `target_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '目标类型',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `update_time` datetime NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_target`(`user_id` ASC, `target_id` ASC, `target_type` ASC) USING BTREE,
  INDEX `idx_target`(`target_id` ASC, `target_type` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 21 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '通用点赞表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_like
-- ----------------------------
INSERT INTO `user_like` VALUES (3, 1, 6, 'celebrity', '2025-04-24 17:13:34', '2025-04-24 17:13:34');
INSERT INTO `user_like` VALUES (4, 1, 5, 'celebrity', '2025-04-24 17:27:08', '2025-04-24 17:27:08');
INSERT INTO `user_like` VALUES (7, 1, 8, 'celebrity', '2025-04-24 19:15:03', '2025-04-24 19:15:03');
INSERT INTO `user_like` VALUES (9, 1, 6, 'craft', '2025-04-24 19:58:42', '2025-04-24 19:58:42');
INSERT INTO `user_like` VALUES (18, 1, 7, 'history', '2025-04-25 19:19:10', '2025-04-25 19:19:10');
INSERT INTO `user_like` VALUES (19, 1, 2, 'craft', '2025-04-25 19:43:45', '2025-04-25 19:43:45');
INSERT INTO `user_like` VALUES (20, 7, 3, 'craft', '2025-04-27 17:45:27', '2025-04-27 17:45:27');

SET FOREIGN_KEY_CHECKS = 1;
