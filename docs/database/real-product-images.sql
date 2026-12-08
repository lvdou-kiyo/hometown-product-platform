-- 将演示商品图片从占位 SVG 换成真实照片（Wikimedia Commons，授权见 image-credits.md）
USE hometown_market;

UPDATE product SET main_image = CASE name
    WHEN '信阳毛尖春茶礼盒' THEN '/demo/real-tea-gift.jpg'
    WHEN '固始笨鸡蛋糕'     THEN '/demo/real-cake-sponge.jpg'
    WHEN '云南鲜花饼礼盒'   THEN '/demo/real-flower-pastry.jpg'
    WHEN '大理手工扎染围巾' THEN '/demo/real-scarf.jpg'
    WHEN '高原冰糖橙'       THEN '/demo/real-orange.jpg'
    WHEN '农家香菇酱'       THEN '/demo/real-mushroom-sauce.jpg'
    WHEN '滑县道口烧鸡'     THEN '/demo/real-roast-chicken.jpg'
    WHEN '兰考蜜薯'         THEN '/demo/real-sweet-potato.jpg'
    WHEN '信阳毛尖春茶'     THEN '/demo/real-tea-green.jpg'
    WHEN '桐柏野山菊花茶'   THEN '/demo/real-chrysanthemum.jpg'
    WHEN '洛阳牡丹瓷摆件'   THEN '/demo/real-porcelain.jpg'
    WHEN '浚县泥咕咕'       THEN '/demo/real-clay-figure.jpg'
    WHEN '西峡猕猴桃'       THEN '/demo/real-kiwi.jpg'
    WHEN '宁陵酥梨'         THEN '/demo/real-pear.jpg'
    WHEN '洛阳牡丹饼'       THEN '/demo/real-flower-pastry.jpg'
    WHEN '沈丘顾家馍'       THEN '/demo/real-bun.jpg'
    WHEN '驻马店小磨香油'   THEN '/demo/real-sesame-oil.jpg'
    WHEN '杞县大蒜'         THEN '/demo/real-garlic.jpg'
    WHEN '信阳板栗仁'       THEN '/demo/real-chestnut.jpg'
    WHEN '潢川空心贡面'     THEN '/demo/real-noodles.jpg'
    WHEN '固始水果萝卜'     THEN '/demo/real-radish.jpg'
    WHEN '商城山茶油'       THEN '/demo/real-camellia-oil.jpg'
    WHEN '新县野生山茶'     THEN '/demo/real-camellia-oil.jpg'
    WHEN '淮滨芡实糕'       THEN '/demo/real-rice-cake.jpg'
    WHEN '罗山豆腐乳'       THEN '/demo/real-tofu.jpg'
    WHEN '光山手工糍粑'     THEN '/demo/real-rice-cake.jpg'
    WHEN '息县香稻丸'       THEN '/demo/real-rice.jpg'
    WHEN '大别山竹编果篮'   THEN '/demo/real-bamboo-basket.jpg'
    ELSE main_image
END;

-- 详情页图集与主图保持一致
UPDATE product_image pi
JOIN product p ON p.id = pi.product_id
SET pi.url = p.main_image;
