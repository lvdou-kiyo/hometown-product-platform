-- 按银基文创在售商品补充货品（名称与价格参考其公开在售商品）
USE mysqlbase;

-- 1. 把 animal 统一成首页筛选用的拼音代码
UPDATE goods SET animal = CASE animal
    WHEN '白虎' THEN 'baihu'
    WHEN '小熊猫' THEN 'xiaoxiongmiao'
    WHEN '兔子' THEN 'tuzi'
    WHEN '老虎' THEN 'laohu'
    WHEN '大象' THEN 'daxiang'
    WHEN '水豚' THEN 'shuipa'
    WHEN '鹦鹉' THEN 'yingwu'
    WHEN '蔬菜' THEN 'qie'
    WHEN '长颈鹿' THEN 'changjinglu'
    WHEN '猴子' THEN 'houzi'
    ELSE 'zonghe'
END;

-- 2. 银基文创同款/同类商品
INSERT INTO goods (name, descr, price, stock, img, category, animal) VALUES
('唐宫动物派对旋转冰箱贴', '唐宫联名款，白虎和小熊猫一起游园', 39.00, 40, '05bingxiangtie.jpg', '冰箱贴', 'zonghe'),
('翡翠海木制冰箱贴', '翡翠海水系配色，木质手感温润', 39.00, 35, '05wbingxiangtie.jpg', '冰箱贴', 'zonghe'),
('长颈鹿合金冰箱贴', '景区磁吸款，长颈鹿造型', 12.80, 80, 'changjlbxt.jpg', '冰箱贴', 'changjinglu'),
('老虎合金冰箱贴', '小老虎抱竹子，磁力很牢', 12.80, 80, '05bxt.jpg', '冰箱贴', 'laohu'),
('白虎毛绒尾巴', '可以别在腰后，园区拍照同款', 58.00, 25, 'hubai.jpg', '挂件', 'baihu'),
('小熊猫大耳发箍', '毛绒耳朵会晃，戴上很出片', 48.00, 30, 'xxmbxt.jpg', '挂件', 'xiaoxiongmiao'),
('屁屁系列白虎挂件', '原创屁屁造型，钥匙包挂都合适', 39.00, 50, '05pipiguajian.jpg', '挂件', 'baihu'),
('屁屁系列小熊猫挂件', '圆滚滚的屁屁，软胶手感', 39.00, 50, '05guajian.jpg', '挂件', 'xiaoxiongmiao'),
('动物王国观光巴士玩具', '白虎、长颈鹿、小熊猫一起坐巴士', 78.00, 20, '05gongzai.jpg', '手作', 'zonghe'),
('唐宫小姐姐游园冰箱贴', '唐宫小姐姐逛动物王国限定款', 45.00, 30, '05bingxiangtie.jpg', '冰箱贴', 'zonghe');
