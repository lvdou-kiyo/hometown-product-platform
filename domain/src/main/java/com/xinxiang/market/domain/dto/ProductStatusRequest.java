package com.xinxiang.market.domain.dto;

import lombok.Data;

import javax.validation.constraints.Pattern;

@Data
public class ProductStatusRequest {
    @Pattern(regexp = "DRAFT|ON_SALE|OFF_SALE", message = "商品状态不合法")
    private String status;
}
