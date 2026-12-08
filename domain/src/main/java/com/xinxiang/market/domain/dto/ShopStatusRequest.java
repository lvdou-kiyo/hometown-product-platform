package com.xinxiang.market.domain.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@Data
public class ShopStatusRequest {
    @Pattern(regexp = "APPROVED|REJECTED|DISABLED", message = "店铺状态不合法")
    private String status;
    @Size(max = 255)
    private String remark;
}
