package com.xinxiang.market.domain.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class LoginRequest {
    @NotBlank(message = "用户名不能为空")
    private String username;
    @NotBlank(message = "密码不能为空")
    private String password;
    @NotBlank(message = "验证码标识不能为空")
    private String captchaKey;
    @NotBlank(message = "验证码不能为空")
    private String captchaCode;
}
