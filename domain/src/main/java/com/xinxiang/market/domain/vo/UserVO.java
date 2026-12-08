package com.xinxiang.market.domain.vo;

import lombok.Data;

@Data
public class UserVO {
    private Long id;
    private String username;
    private String realName;
    private String phone;
    private String role;
    private String status;
    private String avatar;
    private Long shopId;
    private String shopName;
}
