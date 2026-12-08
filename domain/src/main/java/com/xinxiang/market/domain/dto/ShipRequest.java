package com.xinxiang.market.domain.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class ShipRequest {
    @NotBlank(message = "物流单号不能为空")
    @Size(max = 64)
    private String trackingNo;
}
