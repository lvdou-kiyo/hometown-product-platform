-- 清理演示数据里重复上架的商品（19~30 与 7~18 同名同价）
-- 先把购物车里指向重复项的记录并到保留的那一条，再删除重复商品
USE hometown_market;

START TRANSACTION;

UPDATE cart_item SET product_id = 8 WHERE product_id = 20;

DELETE FROM product_review WHERE product_id BETWEEN 19 AND 30;
DELETE FROM product_image  WHERE product_id BETWEEN 19 AND 30;
DELETE FROM cart_item     WHERE product_id BETWEEN 19 AND 30;

DELETE FROM product
WHERE id BETWEEN 19 AND 30
  AND id NOT IN (SELECT DISTINCT product_id FROM order_item);

COMMIT;
