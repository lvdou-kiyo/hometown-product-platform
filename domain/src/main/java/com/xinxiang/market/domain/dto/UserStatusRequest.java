package com.xinxiang.market.domain.dto;

import lombok.Data;

import javax.validation.constraints.Pattern;

@Data
public class UserStatusRequest {
    @Pattern(regexp = "ACTIVE|DISABLED", message = "用户状态不合法")
    private String status;
}
