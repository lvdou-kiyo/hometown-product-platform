-- 把银基文创商品的图片换成实拍图
USE mysqlbase;

UPDATE goods SET img = 'yj-10.jpg' WHERE name = '唐宫动物派对旋转冰箱贴';
UPDATE goods SET img = 'yj-2.jpg'  WHERE name = '翡翠海木制冰箱贴';
UPDATE goods SET img = 'yj-1.jpg'  WHERE name = '长颈鹿合金冰箱贴';
UPDATE goods SET img = 'yj-4.jpg'  WHERE name = '老虎合金冰箱贴';
UPDATE goods SET img = 'yj-5.jpg'  WHERE name = '白虎毛绒尾巴';
UPDATE goods SET img = 'yj-6.jpg'  WHERE name = '小熊猫大耳发箍';
UPDATE goods SET img = 'yj-7.jpg'  WHERE name = '屁屁系列白虎挂件';
UPDATE goods SET img = 'yj-8.jpg'  WHERE name = '屁屁系列小熊猫挂件';

-- 图 9 是毛绒公仔陈列，图 3 是城堡冰箱贴，按图改名字更贴切
UPDATE goods SET name = '动物王国毛绒公仔', descr = '白虎、长颈鹿、小熊猫随机一只', price = 88.00, img = 'yj-9.jpg'
WHERE name = '动物王国观光巴士玩具';

UPDATE goods SET name = '动物王国城堡冰箱贴', descr = '园区大门造型，立体木雕', price = 39.00, img = 'yj-3.jpg'
WHERE name = '唐宫小姐姐游园冰箱贴';
