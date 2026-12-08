-- 新增外地特产：5 个商家 + 36 件商品
-- 关键约束：商品的 shop_id 与 seller_id 必须来自同一家店，用临时表 JOIN 保证不会错挂
USE hometown_market;

START TRANSACTION;

-- 1. 新商家账号（密码统一 123456，与演示账号相同的 BCrypt 值）
INSERT INTO sys_user (username, password, real_name, phone, role, status) VALUES
('sexinjiang', '$2a$10$YZ4PMOd9nZg98OQ7F/NhBuOTHmtaCWtzq4q1ufrIAYe87AqE3RP6O', '西域干果阿孜古丽', '13900000003', 'SELLER', 'ACTIVE'),
('sechang', '$2a$10$YZ4PMOd9nZg98OQ7F/NhBuOTHmtaCWtzq4q1ufrIAYe87AqE3RP6O', '长白山货老韩',     '13900000004', 'SELLER', 'ACTIVE'),
('sechuan', '$2a$10$YZ4PMOd9nZg98OQ7F/NhBuOTHmtaCWtzq4q1ufrIAYe87AqE3RP6O', '川味调料陈姐',     '13900000005', 'SELLER', 'ACTIVE'),
('sejiangnan', '$2a$10$YZ4PMOd9nZg98OQ7F/NhBuOTHmtaCWtzq4q1ufrIAYe87AqE3RP6O', '江南茶食小许',     '13900000006', 'SELLER', 'ACTIVE'),
('seminnan', '$2a$10$YZ4PMOd9nZg98OQ7F/NhBuOTHmtaCWtzq4q1ufrIAYe87AqE3RP6O', '闽南海味阿海',     '13900000007', 'SELLER', 'ACTIVE');

-- 2. 对应店铺（已审核通过）
INSERT INTO merchant_shop (seller_id, name, description, logo, location, status, audit_remark)
SELECT u.id, v.name, v.description, '/demo/tea-shop.svg', v.location, 'APPROVED', '资料完整'
FROM sys_user u
JOIN (
    SELECT 'sexinjiang' AS username, '西域果香干果铺' AS name, '新疆吐鲁番、和田一带的干果与鲜果，人工晾晒。' AS description, '新疆·乌鲁木齐' AS location
    UNION ALL SELECT 'sechang', '长白山山货庄', '吉林长白山林区山货，人参、木耳、蜂蜜和榛蘑。', '吉林·白山'
    UNION ALL SELECT 'sechuan', '川蜀调味坊', '四川汉源花椒、二荆条辣椒与家常泡菜。', '四川·成都'
    UNION ALL SELECT 'sejiangnan', '江南茶食铺', '杭州龙井、杭白菊与江南茶点、青瓷。', '浙江·杭州'
    UNION ALL SELECT 'seminnan', '闽南海味铺', '福建沿海的海带、桂圆干与闽南面线。', '福建·厦门'
) v ON v.username = u.username;

-- 3. 商品清单（shop_name 用于定位店铺，seller_id 从店铺取，杜绝错挂）
CREATE TEMPORARY TABLE tmp_new_product (
    shop_name VARCHAR(80),
    category_id BIGINT,
    name VARCHAR(80),
    subtitle VARCHAR(120),
    description VARCHAR(2000),
    origin VARCHAR(80),
    price DECIMAL(10,2),
    original_price DECIMAL(10,2),
    stock INT,
    sales INT,
    main_image VARCHAR(500)
);

INSERT INTO tmp_new_product VALUES
-- 信阳山水茶铺（河南）
('信阳山水茶铺', 2, '信阳毛尖明前特级', '一芽一叶，栗香高扬', '明前采摘的信阳毛尖，手工杀青揉捻，汤色嫩绿明亮，入口鲜爽回甘。', '河南·信阳', 268.00, 328.00, 60, 46, '/demo/real-tea-green.jpg'),
('信阳山水茶铺', 1, '固始鹅块', '豫南农家散养鹅', '选用固始散养白鹅，老汤卤制，肉质紧实，切片即食或下锅炖煮皆可。', '河南·固始', 68.00, 88.00, 40, 33, '/demo/real-roast-chicken.jpg'),
('信阳山水茶铺', 5, '息县油酥火烧', '层层起酥，麦香浓郁', '息县传统面点，反复擀压起酥，烤至金黄，凉了也酥。', '河南·息县', 26.80, 32.00, 120, 58, '/demo/real-bun.jpg'),
('信阳山水茶铺', 5, '开封花生糕', '花生香浓，入口即化', '开封老式花生糕，花生仁炒香磨粉，配麦芽糖压制，甜而不腻。', '河南·开封', 22.00, 28.00, 150, 71, '/demo/real-cake-sponge.jpg'),
('信阳山水茶铺', 1, '河南烩面', '宽面筋道，羊肉高汤', '河南传统烩面，手工拉扯宽面，配羊肉高汤包，十分钟还原一碗好面。', '河南·郑州', 39.90, 49.00, 200, 96, '/demo/real-noodles.jpg'),

-- 彩云之南特产馆（云南）
('彩云之南特产馆', 2, '普洱熟茶饼', '勐海料，陈香醇厚', '勐海茶区原料发酵压制，汤色红浓，入口顺滑，适合日常煮饮。', '云南·勐海', 168.00, 218.00, 45, 27, '/demo/real-tea-gift.jpg'),
('彩云之南特产馆', 1, '云南野生菌干', '松茸牛肝菌混合装', '云南高山野生菌自然晾晒，泡发后炖鸡、炒饭都鲜。', '云南·楚雄', 96.00, 128.00, 60, 41, '/demo/real-mushroom-sauce.jpg'),
('彩云之南特产馆', 3, '建水紫陶茶杯', '手工拉坯，柴烧成器', '建水紫陶手工拉坯，无釉磨光，杯壁细腻，泡茶不夺香。', '云南·建水', 128.00, 168.00, 30, 19, '/demo/real-porcelain.jpg'),
('彩云之南特产馆', 4, '昭通糖心苹果', '高原日照，糖心明显', '昭通高原种植，昼夜温差大，果心糖化明显，脆甜多汁。', '云南·昭通', 39.90, 49.90, 300, 152, '/demo/real2-apple.jpg'),
('彩云之南特产馆', 5, '云南薄皮核桃', '手剥即开，仁香饱满', '云南漾濞薄皮核桃，壳薄仁满，生食或烘焙都合适。', '云南·漾濞', 45.00, 58.00, 180, 87, '/demo/real2-walnut.jpg'),

-- 西域果香干果铺（新疆）
('西域果香干果铺', 5, '吐鲁番葡萄干', '自然晾房风干', '吐鲁番无核白葡萄自然晾房风干，颗粒饱满，甜度高而不齁。', '新疆·吐鲁番', 32.80, 39.90, 260, 143, '/demo/real2-raisins.jpg'),
('西域果香干果铺', 5, '和田大枣', '肉厚核小，自然晒干', '和田骏枣自然晒干，皮薄肉厚，煮粥、泡茶、直接吃都合适。', '新疆·和田', 29.90, 36.00, 320, 188, '/demo/real2-dates.jpg'),
('西域果香干果铺', 4, '库尔勒香梨', '皮薄汁多，清甜带香', '库尔勒香梨，果皮薄、果肉细，入口有淡淡梨香。', '新疆·库尔勒', 49.90, 59.90, 220, 121, '/demo/real-pear.jpg'),
('西域果香干果铺', 4, '阿克苏冰糖心苹果', '果心透明，脆甜多汁', '阿克苏红旗坡产区，日照充足，果心糖化明显。', '新疆·阿克苏', 59.90, 69.90, 260, 164, '/demo/real2-apple.jpg'),
('西域果香干果铺', 5, '新疆薄皮核桃', '一捏就开，仁香不涩', '新疆薄皮核桃，壳薄如纸，核桃仁饱满，无哈喇味。', '新疆·喀什', 42.00, 52.00, 240, 133, '/demo/real2-walnut.jpg'),

-- 长白山山货庄（吉林）
('长白山山货庄', 1, '长白山红参片', '五年根，切片装', '长白山五年生红参切片，色红质实，泡水、炖汤都方便。', '吉林·白山', 298.00, 368.00, 50, 24, '/demo/real2-ginseng.jpg'),
('长白山山货庄', 1, '东北黑木耳', '秋耳肉厚，泡发率高', '长白山秋耳，耳片厚实，冷水泡发后爽脆，凉拌炒菜都行。', '吉林·延边', 36.00, 45.00, 200, 118, '/demo/real2-wood-ear.jpg'),
('长白山山货庄', 5, '椴树原蜜', '低温灌装，花香清甜', '长白山椴树花期采收，波美度高，结晶细腻，冲水直接喝。', '吉林·抚松', 78.00, 98.00, 90, 62, '/demo/real2-honey.jpg'),
('长白山山货庄', 1, '榛蘑干', '炖鸡必备山珍', '长白山野生榛蘑晒干，泡发后炖小鸡，汤汁浓香。', '吉林·白山', 58.00, 72.00, 120, 74, '/demo/real-mushroom-sauce.jpg'),
('长白山山货庄', 1, '五常稻花香大米', '当季新米，粒粒饱满', '五常稻花香2号，当季新米真空包装，蒸出来油亮有嚼劲。', '黑龙江·五常', 89.00, 108.00, 180, 97, '/demo/real-rice.jpg'),
('长白山山货庄', 5, '长白山榛子', '开口榛子，仁香酥脆', '长白山野生榛子炒制开口，果仁饱满，越嚼越香。', '吉林·通化', 46.00, 56.00, 160, 83, '/demo/real-chestnut.jpg'),

-- 川蜀调味坊（四川）
('川蜀调味坊', 6, '汉源花椒', '麻香突出，颗粒饱满', '汉源清溪花椒，色红油润，麻味纯正，炝锅、做花椒油都合适。', '四川·雅安', 42.00, 52.00, 200, 132, '/demo/real2-sichuan-pepper.jpg'),
('川蜀调味坊', 6, '二荆条辣椒面', '香而不燥，红油鲜亮', '二荆条干辣椒石臼舂制，辣度温和，泼油后颜色红亮。', '四川·成都', 28.00, 35.00, 260, 176, '/demo/real2-chili-powder.jpg'),
('川蜀调味坊', 6, '四川老坛泡菜', '乳酸发酵，酸脆爽口', '老坛乳酸发酵的萝卜、豇豆和仔姜，开袋即食，也能炒肉。', '四川·眉山', 26.80, 32.00, 220, 141, '/demo/real2-pickles.jpg'),
('川蜀调味坊', 6, '夹江豆腐乳', '百年工艺，佐粥下饭', '夹江腐乳，黄豆自然发酵，入口绵软，咸鲜回甜。', '四川·乐山', 24.00, 30.00, 180, 105, '/demo/real-tofu.jpg'),

-- 江南茶食铺（浙江）
('江南茶食铺', 2, '西湖龙井', '明前嫩芽，豆香清雅', '西湖产区明前龙井，扁平挺直，冲泡后豆香明显。', '浙江·杭州', 320.00, 398.00, 60, 38, '/demo/real-tea-green.jpg'),
('江南茶食铺', 5, '桂花糕', '糯米软糯，桂花清甜', '杭州传统桂花糕，糯米粉配糖桂花蒸制，冷吃热吃都软糯。', '浙江·杭州', 25.80, 32.00, 200, 116, '/demo/real-cake-sponge.jpg'),
('江南茶食铺', 5, '定胜糕', '米香微甜，现蒸现发', '江南定胜糕，粳米粉与糯米粉配比，蒸后松软，带淡淡豆沙香。', '浙江·嘉兴', 23.80, 29.00, 180, 94, '/demo/real-rice-cake.jpg'),
('江南茶食铺', 2, '杭白菊', '朵大瓣厚，清香回甘', '桐乡杭白菊，花朵完整，冲泡后汤色浅黄，适合日常饮用。', '浙江·嘉兴', 36.00, 45.00, 160, 88, '/demo/real-chrysanthemum.jpg'),
('江南茶食铺', 3, '真丝方巾', '桑蚕丝，手工卷边', '杭州桑蚕丝方巾，手工卷边，印花清雅，可做头巾或包饰。', '浙江·杭州', 168.00, 218.00, 40, 21, '/demo/real-scarf.jpg'),
('江南茶食铺', 3, '龙泉青瓷茶杯', '梅子青釉，手工修坯', '龙泉青瓷茶杯，梅子青釉色温润，杯口圆润顺手。', '浙江·丽水', 138.00, 178.00, 50, 26, '/demo/real-porcelain.jpg'),

-- 闽南海味铺（福建）
('闽南海味铺', 1, '霞浦日晒海带', '厚实无沙，泡发率高', '霞浦春季海带日晒而成，叶片厚实，炖汤凉拌都鲜。', '福建·宁德', 32.00, 40.00, 240, 137, '/demo/real2-seaweed.jpg'),
('闽南海味铺', 5, '莆田桂圆干', '肉厚核小，甜香浓郁', '莆田乌龙岭桂圆，古法烘焙，果肉厚实，泡水煮粥都合适。', '福建·莆田', 38.00, 46.00, 200, 112, '/demo/real2-longan.jpg'),
('闽南海味铺', 2, '安溪铁观音', '兰花香，七泡有余', '安溪感德铁观音，传统工艺制作，香气清高，耐冲泡。', '福建·泉州', 158.00, 198.00, 90, 47, '/demo/real-tea-gift.jpg'),
('闽南海味铺', 1, '闽南手工面线', '细如发丝，久煮不糊', '闽南手工面线，日晒定型，煮汤或拌麻油都顺滑。', '福建·泉州', 28.00, 35.00, 220, 103, '/demo/real-noodles.jpg'),
('闽南海味铺', 3, '竹编蒸笼', '毛竹手工编织', '闽南毛竹手工蒸笼，透气不积水，蒸包子蒸海鲜都合适。', '福建·南平', 68.00, 85.00, 80, 34, '/demo/real-bamboo-basket.jpg');

-- 4. 写入商品：seller_id 直接取店铺的 seller_id
INSERT INTO product (shop_id, seller_id, category_id, name, subtitle, description, origin, price, original_price, stock, sales, main_image, status)
SELECT s.id, s.seller_id, t.category_id, t.name, t.subtitle, t.description, t.origin, t.price, t.original_price, t.stock, t.sales, t.main_image, 'ON_SALE'
FROM tmp_new_product t
JOIN merchant_shop s ON s.name = t.shop_name;

-- 5. 详情页图集
INSERT INTO product_image (product_id, url, sort)
SELECT p.id, p.main_image, 0
FROM product p
JOIN merchant_shop s ON s.id = p.shop_id
WHERE s.name IN ('西域果香干果铺', '长白山山货庄', '川蜀调味坊', '江南茶食铺', '闽南海味铺');

DROP TEMPORARY TABLE tmp_new_product;

COMMIT;
