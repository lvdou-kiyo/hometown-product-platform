package com.xinxiang.market.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinxiang.market.domain.entity.CartItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CartItemMapper extends BaseMapper<CartItem> {
}
