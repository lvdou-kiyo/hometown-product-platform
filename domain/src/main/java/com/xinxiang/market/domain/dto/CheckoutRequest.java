package com.xinxiang.market.domain.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

@Data
public class CheckoutRequest {
    @NotEmpty(message = "请选择要结算的商品")
    private List<Long> cartItemIds;
    @NotNull(message = "请选择收货地址")
    private Long addressId;
    @Size(max = 255)
    private String remark;
}
