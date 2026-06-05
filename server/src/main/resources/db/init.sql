-- 初始化超级管理员账号

-- 初始化汉服历史数据
INSERT INTO hanfu_history (title, content, image, create_time, update_time, deleted) VALUES
('汉服的起源与发展', '汉服，是汉族的传统服饰，起源于黄帝时期，历经夏、商、周、秦、汉等朝代的发展，形成了独特的服饰文化体系。', '/upload/history/origin.jpg', NOW(), NOW(), false),
('汉服的基本形制', '汉服的基本形制包括上衣下裳、深衣、襦裙等。每种形制都有其特定的穿着场合和礼仪规范。', '/upload/history/style.jpg', NOW(), NOW(), false),
('汉服的文化内涵', '汉服不仅是一种服饰，更是中华文化的重要载体，体现了"天人合一"的哲学思想和"礼"的文化精神。', '/upload/history/culture.jpg', NOW(), NOW(), false);

-- 初始化汉服名人数据
INSERT INTO hanfu_celebrity (name, description, image, create_time, update_time, deleted) VALUES
('徐娇', '著名演员，汉服文化推广者，致力于汉服文化的传播与推广。', '/upload/celebrity/xujiao.jpg', NOW(), NOW(), false),
('方文山', '著名作词人，汉服文化爱好者，多次在公开场合穿着汉服。', '/upload/celebrity/fangwenshan.jpg', NOW(), NOW(), false),
('李子柒', '知名视频创作者，以汉服为特色，向世界展示中国传统文化。', '/upload/celebrity/liziqi.jpg', NOW(), NOW(), false),
('张艺兴', '著名歌手、演员，多次在重要场合穿着汉服，推广传统文化。', '/upload/celebrity/zhangyixing.jpg', NOW(), NOW(), false);

-- 初始化用户数据
INSERT INTO user (username, password, nickname, email, phone, role, create_time, update_time, deleted) VALUES
('admin', 'admin123', '系统管理员', 'admin@example.com', '13800138000', 'admin', NOW(), NOW(), false),
('user', 'user123', '小明', 'user@example.com', '13800138001', 'user', NOW(), NOW(), false);

-- 初始化汉服分类数据
INSERT INTO product_category (name, description, create_time, update_time, deleted) VALUES
('上衣', '包括襦、衫、袄等各类上衣', NOW(), NOW(), false),
('下裳', '包括裙、裤等各类下装', NOW(), NOW(), false),
('配饰', '包括腰带、发饰、鞋袜等', NOW(), NOW(), false);

-- 初始化汉服数据
INSERT INTO hanfu_product (name, description, price, stock, images, create_time, update_time, deleted) VALUES
('明制襦裙', '明代风格的襦裙，采用优质面料制作', 299.00, 100,  '/upload/products/mingzhi.jpg', NOW(), NOW(), false),
('汉制深衣', '汉代风格的深衣，典雅大方', 399.00, 50,  '/upload/products/hanzhi.jpg', NOW(), NOW(), false),
('唐制齐胸襦裙', '唐代风格的齐胸襦裙，华丽优雅', 499.00, 80,  '/upload/products/tangzhi.jpg', NOW(), NOW(), false);

-- 初始化地址数据
INSERT INTO address (user_id, receiver, phone, province, city, district, detail, is_default, create_time, update_time, deleted) VALUES
(1, '张三', '13800138000', '广东省', '深圳市', '南山区', '科技园', true, NOW(), NOW(), false),
(2, '李四', '13800138001', '北京市', '北京市', '朝阳区', '三里屯', true, NOW(), NOW(), false); 