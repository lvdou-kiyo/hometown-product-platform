package com.xinxiang.market.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinxiang.market.domain.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {
    @Select("SELECT COALESCE(SUM(total_amount), 0) FROM trade_order WHERE status IN ('PAID','SHIPPED','COMPLETED')")
    BigDecimal totalSales();
}
