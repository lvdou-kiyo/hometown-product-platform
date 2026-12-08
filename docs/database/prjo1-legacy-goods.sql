-- 恢复 prjo1 原有"动物文创小铺"所需的 goods / cart 表
USE mysqlbase;

DROP TABLE IF EXISTS cart;
DROP TABLE IF EXISTS goods;

CREATE TABLE goods (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(80) NOT NULL,
    descr VARCHAR(255),
    price DOUBLE NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    img VARCHAR(255),
    category VARCHAR(40),
    animal VARCHAR(40)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE cart (
    cid INT PRIMARY KEY AUTO_INCREMENT,
    uid INT NOT NULL,
    gid INT NOT NULL,
    num INT NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO goods (name, descr, price, stock, img, category, animal) VALUES
('白虎毛绒玩偶', '奶白色小老虎，抱起来软乎乎', 89.00, 30, 'hubai.jpg', '毛绒玩偶', '白虎'),
('小熊猫毛绒玩偶', '胖乎乎的尾巴，摸起来像云', 79.00, 25, 'xiaoxiongmao.jpg', '毛绒玩偶', '小熊猫'),
('小熊猫玩偶挂件', '可以挂在包上的小熊猫', 39.00, 60, 'xxmwanou.jpg', '挂件', '小熊猫'),
('兔子毛绒玩偶', '长耳朵垂下来，超好抱', 69.00, 40, 'tuwanou.jpg', '毛绒玩偶', '兔子'),
('老虎毛绒玩偶', '圆脑袋小老虎，表情憨憨的', 85.00, 20, 'hu wanou.jpg', '毛绒玩偶', '老虎'),
('大象毛绒玩偶', '长鼻子可以绕手腕', 95.00, 18, 'daxiang.jpg', '毛绒玩偶', '大象'),
('水豚玩偶', '一只永远很放松的水豚', 88.00, 22, 'shuitun.jpg', '毛绒玩偶', '水豚'),
('鹦鹉毛绒玩偶', '彩色羽毛，站在桌上很精神', 66.00, 26, 'yingwu.jpg', '毛绒玩偶', '鹦鹉'),
('茄子玩偶', '紫色小茄子，捏一下会回弹', 45.00, 50, 'qie.jpg', '毛绒玩偶', '蔬菜'),
('茄子抱枕', '半个手臂长的茄子抱枕', 58.00, 35, 'qiebaozhen.jpg', '抱枕', '蔬菜'),
('兔子冰箱贴', '贴在冰箱上的小兔子', 19.90, 120, 'tubxt.jpg', '冰箱贴', '兔子'),
('小熊猫冰箱贴', '小熊猫抱着竹子', 19.90, 120, 'xxmbxt.jpg', '冰箱贴', '小熊猫'),
('长颈鹿冰箱贴', '长脖子刚好夹住便签', 22.90, 100, 'changjlbxt.jpg', '冰箱贴', '长颈鹿'),
('猴子冰箱贴', '猴年款，库存不多', 21.90, 80, 'houzibxt.jpg', '冰箱贴', '猴子'),
('动物笔记本', '封面是手绘小动物', 25.00, 90, '05bijiben.jpg', '文具', '综合'),
('动物冰箱贴套装', '一组四枚，送人很合适', 39.00, 70, '05bingxiangtie.jpg', '冰箱贴', '综合'),
('动物钥匙挂件', '金属扣，挂钥匙不掉', 29.00, 85, '05guajian.jpg', '挂件', '综合'),
('皮皮挂件', '毛线织的小怪兽', 26.00, 60, '05pipiguajian.jpg', '挂件', '怪兽'),
('大号毛绒挂件', '书包上挂一个刚好', 45.00, 45, '05daguajian.jpg', '挂件', '综合'),
('手串', '木珠手串，绕两圈', 35.00, 55, '05shouchijing.jpg', '手作', '综合'),
('动物书签', '夹在书里的小惊喜', 12.90, 150, '05shuqian.jpg', '文具', '综合'),
('公仔钥匙扣', '小小一只，软软的', 32.00, 65, '05gongzai.jpg', '挂件', '综合'),
('白色冰箱贴', '极简款，贴哪都好看', 18.90, 110, '05wbingxiangtie.jpg', '冰箱贴', '综合'),
('迷你冰箱贴', '指甲盖大小，一板六枚', 15.90, 130, '05bxt.jpg', '冰箱贴', '综合');
