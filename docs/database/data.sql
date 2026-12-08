USE hometown_market;
SET NAMES utf8mb4;

INSERT INTO product_category (id, name, icon, sort, status) VALUES
    (1, '地方特产', 'Goods', 10, 'ENABLED'),
    (2, '茶叶饮品', 'CoffeeCup', 20, 'ENABLED'),
    (3, '传统手作', 'Brush', 30, 'ENABLED'),
    (4, '水果生鲜', 'Orange', 40, 'ENABLED'),
    (5, '休闲零食', 'Food', 50, 'ENABLED'),
    (6, '调味食材', 'Dish', 60, 'ENABLED');

INSERT INTO sys_user (id, username, password, real_name, phone, role, status, deleted) VALUES
    (1, 'admin01', '$2a$10$YZ4PMOd9nZg98OQ7F/NhBuOTHmtaCWtzq4q1ufrIAYe87AqE3RP6O', '平台管理员', '13800000001', 'ADMIN', 'ACTIVE', 0),
    (2, 'sexinyang', '$2a$10$YZ4PMOd9nZg98OQ7F/NhBuOTHmtaCWtzq4q1ufrIAYe87AqE3RP6O', '信阳茶农小周', '13800000002', 'SELLER', 'ACTIVE', 0),
    (3, 'seyunnan', '$2a$10$YZ4PMOd9nZg98OQ7F/NhBuOTHmtaCWtzq4q1ufrIAYe87AqE3RP6O', '云南合作社阿李', '13800000003', 'SELLER', 'ACTIVE', 0),
    (4, 'customer01', '$2a$10$YZ4PMOd9nZg98OQ7F/NhBuOTHmtaCWtzq4q1ufrIAYe87AqE3RP6O', '王同学', '13900000001', 'CUSTOMER', 'ACTIVE', 0),
    (5, 'customer02', '$2a$10$YZ4PMOd9nZg98OQ7F/NhBuOTHmtaCWtzq4q1ufrIAYe87AqE3RP6O', '赵同学', '13900000002', 'CUSTOMER', 'ACTIVE', 0);

INSERT INTO user_address
    (id, user_id, receiver_name, phone, province, city, district, detail, default_flag)
VALUES
    (1, 4, '王同学', '13900000001', '河南省', '新乡市', '红旗区', '华兰大道东段88号', 1),
    (2, 5, '赵同学', '13900000002', '河南省', '郑州市', '金水区', '文化路100号', 1);

INSERT INTO merchant_shop
    (id, seller_id, name, description, logo, location, status, audit_remark)
VALUES
    (1, 2, '信阳山水茶铺', '来自信阳毛尖核心产区的农家茶铺。', '/demo/tea-shop.svg', '河南·信阳', 'APPROVED', '资料完整'),
    (2, 3, '彩云之南特产馆', '云南高原农产品与传统手作集合店。', '/demo/yn-shop.svg', '云南·昆明', 'APPROVED', '资料完整');

INSERT INTO product
    (id, shop_id, seller_id, category_id, name, subtitle, description, origin, price, original_price, stock, sales, main_image, status)
VALUES
    (1, 1, 2, 2, '信阳毛尖春茶礼盒', '明前嫩芽，清香回甘', '精选信阳毛尖核心产区春茶，传统工艺炒制，汤色清亮，适合自饮和送礼。', '河南信阳', 128.00, 168.00, 120, 38, '/demo/tea.svg', 'ON_SALE'),
    (2, 1, 2, 5, '固始笨鸡蛋糕', '手工烘焙，松软香甜', '选用本地鸡蛋和优质小麦粉，低温烘焙，独立包装。', '河南固始', 29.90, 36.00, 200, 65, '/demo/cake.svg', 'ON_SALE'),
    (3, 2, 3, 1, '云南鲜花饼礼盒', '玫瑰入馅，酥香清甜', '采用云南食用玫瑰制作，层层酥皮，花香自然。', '云南昆明', 49.90, 59.90, 150, 92, '/demo/rose-cake.svg', 'ON_SALE'),
    (4, 2, 3, 3, '大理手工扎染围巾', '植物染布，每件纹理不同', '白族传统扎染工艺，天然植物染料，柔软亲肤。', '云南大理', 89.00, 109.00, 35, 21, '/demo/scarf.svg', 'ON_SALE'),
    (5, 2, 3, 4, '高原冰糖橙', '现摘现发，酸甜多汁', '云南高原日照充足，果肉细嫩，产地直发。', '云南玉溪', 39.80, 49.80, 80, 47, '/demo/orange.svg', 'ON_SALE'),
    (6, 1, 2, 6, '农家香菇酱', '拌饭拌面，香辣下饭', '选用椴木香菇和本地辣椒慢火熬制，无额外防腐剂。', '河南西峡', 19.90, 24.90, 300, 128, '/demo/sauce.svg', 'ON_SALE');

INSERT INTO product_image (product_id, url, sort) VALUES
    (1, '/demo/tea.svg', 0),
    (1, '/demo/tea-2.svg', 1),
    (3, '/demo/rose-cake.svg', 0),
    (4, '/demo/scarf.svg', 0),
    (5, '/demo/orange.svg', 0),
    (6, '/demo/sauce.svg', 0);

INSERT INTO cart_item (id, user_id, product_id, quantity) VALUES
    (1, 4, 3, 2),
    (2, 4, 4, 1),
    (3, 5, 1, 1);

INSERT INTO trade_order
    (id, order_no, buyer_id, shop_id, total_amount, status, receiver_name, receiver_phone, receiver_address,
     remark, tracking_no, payment_time, shipping_time, completed_at, created_at)
VALUES
    (1, 'SC202612050001', 4, 2, 99.80, 'PENDING_PAYMENT', '王同学', '13900000001', '河南省新乡市红旗区华兰大道东段88号', '周末送达', NULL, NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 20 MINUTE)),
    (2, 'SC202612050002', 5, 1, 128.00, 'PAID', '赵同学', '13900000002', '河南省郑州市金水区文化路100号', '', NULL, DATE_SUB(NOW(), INTERVAL 2 HOUR), NULL, NULL, DATE_SUB(NOW(), INTERVAL 3 HOUR)),
    (3, 'SC202612050003', 4, 2, 89.00, 'SHIPPED', '王同学', '13900000001', '河南省新乡市红旗区华兰大道东段88号', '', 'SF1234567890', DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), NULL, DATE_SUB(NOW(), INTERVAL 3 DAY)),
    (4, 'SC202612050004', 5, 1, 49.80, 'COMPLETED', '赵同学', '13900000002', '河南省郑州市金水区文化路100号', '', 'YT9876543210', DATE_SUB(NOW(), INTERVAL 6 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 7 DAY));

INSERT INTO order_item
    (id, order_id, product_id, product_name, product_image, price, quantity, subtotal)
VALUES
    (1, 1, 3, '云南鲜花饼礼盒', '/demo/rose-cake.svg', 49.90, 2, 99.80),
    (2, 2, 1, '信阳毛尖春茶礼盒', '/demo/tea.svg', 128.00, 1, 128.00),
    (3, 3, 4, '大理手工扎染围巾', '/demo/scarf.svg', 89.00, 1, 89.00),
    (4, 4, 2, '固始笨鸡蛋糕', '/demo/cake.svg', 29.90, 1, 29.90),
    (5, 4, 6, '农家香菇酱', '/demo/sauce.svg', 19.90, 1, 19.90);

INSERT INTO payment_record (order_id, payment_no, amount, status, paid_at) VALUES
    (2, 'PAY202612050002', 128.00, 'SUCCESS', DATE_SUB(NOW(), INTERVAL 2 HOUR)),
    (3, 'PAY202612050003', 89.00, 'SUCCESS', DATE_SUB(NOW(), INTERVAL 2 DAY)),
    (4, 'PAY202612050004', 49.80, 'SUCCESS', DATE_SUB(NOW(), INTERVAL 6 DAY));

INSERT INTO product_review
    (order_id, order_item_id, product_id, buyer_id, score, content)
VALUES
    (4, 4, 2, 5, 5, '鸡蛋糕很松软，包装也很完整。'),
    (4, 5, 6, 5, 4, '香菇酱很下饭，辣度适中。');

INSERT INTO sys_notification (user_id, title, content, type, read_flag, related_id) VALUES
    (2, '收到新订单', '订单 SC202612050002 已付款，请及时发货。', 'PAY', 0, 2),
    (3, '收到新订单', '订单 SC202612050001 等待买家付款。', 'ORDER', 1, 1),
    (4, '商家已发货', '订单 SC202612050003 已发货，物流单号：SF1234567890。', 'SHIP', 0, 3);
