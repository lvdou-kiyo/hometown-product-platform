package com.xinxiang.market.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CaptchaVO {
    private String key;
    private String image;
    private long expiresIn;
}
