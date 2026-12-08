package com.xinxiang.market.domain.dto;

import lombok.Data;

import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@Data
public class ProfileRequest {
    @Size(max = 32)
    private String realName;
    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
    @Size(max = 255)
    private String avatar;
}
