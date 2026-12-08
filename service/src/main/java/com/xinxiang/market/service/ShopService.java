package com.xinxiang.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xinxiang.market.common.api.ResultCode;
import com.xinxiang.market.common.exception.BusinessException;
import com.xinxiang.market.domain.entity.MerchantShop;
import com.xinxiang.market.mapper.MerchantShopMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ShopService {
    private final MerchantShopMapper shopMapper;

    public MerchantShop sellerShop(Long sellerId) {
        MerchantShop shop = shopMapper.selectOne(new LambdaQueryWrapper<MerchantShop>()
                .eq(MerchantShop::getSellerId, sellerId)
                .last("LIMIT 1"));
        if (shop == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "商家店铺不存在");
        }
        return shop;
    }

    public List<MerchantShop> list(String status) {
        LambdaQueryWrapper<MerchantShop> wrapper = new LambdaQueryWrapper<MerchantShop>()
                .orderByDesc(MerchantShop::getCreatedAt);
        if (status != null && !status.trim().isEmpty()) {
            wrapper.eq(MerchantShop::getStatus, status);
        }
        return shopMapper.selectList(wrapper);
    }

    public void changeStatus(Long id, String status, String remark) {
        if (!"APPROVED".equals(status) && !"REJECTED".equals(status)
                && !"DISABLED".equals(status)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "店铺状态不合法");
        }
        MerchantShop shop = shopMapper.selectById(id);
        if (shop == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "店铺不存在");
        }
        shop.setStatus(status);
        shop.setAuditRemark(remark);
        shopMapper.updateById(shop);
    }
}
