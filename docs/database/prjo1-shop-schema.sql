-- prjo1 文创小铺：数据库结构与演示数据
CREATE DATABASE IF NOT EXISTS mysqlbase DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE mysqlbase;

DROP TABLE IF EXISTS order_item;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS cart;
DROP TABLE IF EXISTS product;
DROP TABLE IF EXISTS app_user;

CREATE TABLE app_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(32) NOT NULL UNIQUE,
    password VARCHAR(128) NOT NULL,
    real_name VARCHAR(32) NOT NULL,
    is_admin TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE product (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(80) NOT NULL,
    subtitle VARCHAR(120),
    category VARCHAR(40) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    original_price DECIMAL(10,2),
    stock INT NOT NULL DEFAULT 0,
    sales INT NOT NULL DEFAULT 0,
    image VARCHAR(255) NOT NULL,
    description VARCHAR(2000),
    status VARCHAR(16) NOT NULL DEFAULT 'ON_SALE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE cart (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    qty INT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_product (user_id, product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(32) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    total DECIMAL(10,2) NOT NULL,
    status VARCHAR(16) NOT NULL DEFAULT 'PAID',
    receiver VARCHAR(32) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    address VARCHAR(200) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE order_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    name VARCHAR(80) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    qty INT NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 口令为 SHA-256：demo 的密码是 123456，admin 的密码是 admin123
INSERT INTO app_user (username, password, real_name, is_admin) VALUES
('demo',  '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '林同学', 0),
('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', '店铺管理员', 1);

INSERT INTO product (name, subtitle, category, price, original_price, stock, sales, image, description) VALUES
('青瓷手作茶杯', '龙泉梅子青，手工修坯', '茶器', 138.00, 178.00, 50, 126, '/img/p-teacup.jpg', '龙泉青瓷手工茶杯，釉色温润，杯口圆润顺手，适合日常泡茶。'),
('粗陶公道杯', '柴烧质感，分茶不挂壁', '茶器', 96.00, 128.00, 40, 88, '/img/p-pitcher.jpg', '粗陶柴烧公道杯，壶嘴断水利落，配青瓷或白瓷茶具都好看。'),
('手编竹篮', '毛竹手工编织，透气耐用', '家居', 68.00, 85.00, 80, 64, '/img/p-basket.jpg', '手工竹编收纳篮，可放水果、茶点或杂物，越用越有光泽。'),
('亚麻桌旗', '植物染，素色百搭', '家居', 59.00, 75.00, 120, 92, '/img/p-cloth.jpg', '亚麻植物染桌旗，垂坠自然，铺在木桌上很衬茶席。'),
('桂花乌龙', '窨制三次，桂花香透', '茶叶', 88.00, 108.00, 100, 210, '/img/p-tea.jpg', '秋季桂花窨制乌龙茶，干茶带桂花香，冲泡后香气清扬。'),
('白毫银针', '一芽一叶，清甜回甘', '茶叶', 168.00, 198.00, 60, 143, '/img/p-white-tea.jpg', '福鼎白毫银针，芽头肥壮，汤色浅杏，入口清甜。'),
('柴烧马克杯', '每一只纹理都不同', '茶器', 79.00, 99.00, 70, 57, '/img/p-mug.jpg', '柴烧马克杯，杯身有自然落灰釉，握感厚实。'),
('手作香薰蜡烛', '大豆蜡，雪松与柑橘', '香氛', 69.00, 86.00, 90, 73, '/img/p-candle.jpg', '大豆蜡手工灌装，雪松前调、柑橘尾调，燃烧约 30 小时。'),
('棉麻抱枕套', '植物染，45×45', '家居', 49.00, 62.00, 150, 118, '/img/p-cushion.jpg', '棉麻抱枕套，植物染色，颜色柔和，隐形拉链好拆洗。'),
('手工皂礼盒', '三块装，冷制工艺', '香氛', 58.00, 72.00, 100, 66, '/img/p-soap.jpg', '冷制手工皂三块装，橄榄油基底，泡沫细腻不紧绷。'),
('原木托盘', '整木挖制，无拼接', '家居', 88.00, 110.00, 60, 45, '/img/p-tray.jpg', '整木挖制托盘，边缘打磨圆润，端茶端点心都稳。'),
('帆布托特包', '厚磅帆布，可装电脑', '杂货', 76.00, 95.00, 110, 132, '/img/p-bag.jpg', '16 安帆布托特包，内衬加厚，日常通勤和买菜都合适。');
