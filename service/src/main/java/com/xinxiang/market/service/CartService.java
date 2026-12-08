package com.xinxiang.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xinxiang.market.common.api.ResultCode;
import com.xinxiang.market.common.exception.BusinessException;
import com.xinxiang.market.domain.dto.CartRequest;
import com.xinxiang.market.domain.entity.CartItem;
import com.xinxiang.market.domain.entity.MerchantShop;
import com.xinxiang.market.domain.entity.Product;
import com.xinxiang.market.domain.vo.CartItemVO;
import com.xinxiang.market.mapper.CartItemMapper;
import com.xinxiang.market.mapper.MerchantShopMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {
    private final CartItemMapper cartMapper;
    private final ProductService productService;
    private final MerchantShopMapper shopMapper;

    @Transactional
    public void add(Long userId, CartRequest request) {
        Product product = productService.requireOnSale(request.getProductId());
        CartItem item = cartMapper.selectOne(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .eq(CartItem::getProductId, request.getProductId())
                .last("LIMIT 1"));
        int quantity = request.getQuantity();
        if (item == null) {
            item = new CartItem();
            item.setUserId(userId);
            item.setProductId(product.getId());
            item.setQuantity(quantity);
            cartMapper.insert(item);
        } else {
            quantity += item.getQuantity();
            item.setQuantity(quantity);
            cartMapper.updateById(item);
        }
        if (quantity > product.getStock()) {
            throw new BusinessException(ResultCode.CONFLICT, "商品库存不足");
        }
    }

    public List<CartItemVO> list(Long userId) {
        List<CartItem> items = cartMapper.selectList(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .orderByDesc(CartItem::getCreatedAt));
        if (items.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> productIds = items.stream().map(CartItem::getProductId).collect(Collectors.toList());
        Map<Long, Product> products = productIds.stream()
                .map(productService::require)
                .collect(Collectors.toMap(Product::getId, Function.identity()));
        List<Long> shopIds = products.values().stream().map(Product::getShopId).distinct().collect(Collectors.toList());
        Map<Long, MerchantShop> shops = shopMapper.selectBatchIds(shopIds).stream()
                .collect(Collectors.toMap(MerchantShop::getId, Function.identity()));
        List<CartItemVO> result = new ArrayList<>();
        for (CartItem item : items) {
            Product product = products.get(item.getProductId());
            if (product == null) continue;
            CartItemVO vo = new CartItemVO();
            vo.setId(item.getId());
            vo.setProductId(product.getId());
            vo.setShopId(product.getShopId());
            MerchantShop shop = shops.get(product.getShopId());
            vo.setShopName(shop == null ? "-" : shop.getName());
            vo.setProductName(product.getName());
            vo.setProductImage(product.getMainImage());
            vo.setPrice(product.getPrice());
            vo.setQuantity(item.getQuantity());
            vo.setStock(product.getStock());
            vo.setSubtotal(product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            vo.setAvailable("ON_SALE".equals(product.getStatus()) && product.getStock() >= item.getQuantity());
            result.add(vo);
        }
        return result;
    }

    public void update(Long id, Long userId, int quantity) {
        CartItem item = requireOwned(id, userId);
        Product product = productService.require(item.getProductId());
        if (quantity > product.getStock()) {
            throw new BusinessException(ResultCode.CONFLICT, "商品库存不足");
        }
        item.setQuantity(quantity);
        cartMapper.updateById(item);
    }

    public void remove(Long id, Long userId) {
        requireOwned(id, userId);
        cartMapper.deleteById(id);
    }

    public List<CartItem> selected(Long userId, List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "请选择商品");
        }
        List<CartItem> items = cartMapper.selectList(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .in(CartItem::getId, ids));
        if (items.size() != ids.stream().distinct().count()) {
            throw new BusinessException(ResultCode.FORBIDDEN, "购物车数据无效");
        }
        return items;
    }

    public void removeItems(Long userId, List<Long> ids) {
        cartMapper.delete(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .in(CartItem::getId, ids));
    }

    private CartItem requireOwned(Long id, Long userId) {
        CartItem item = cartMapper.selectById(id);
        if (item == null || !userId.equals(item.getUserId())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "购物车商品不存在");
        }
        return item;
    }
}
