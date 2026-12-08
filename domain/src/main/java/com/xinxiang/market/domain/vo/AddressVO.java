package com.xinxiang.market.domain.vo;

import lombok.Data;

@Data
public class AddressVO {
    private Long id;
    private String receiverName;
    private String phone;
    private String province;
    private String city;
    private String district;
    private String detail;
    private Boolean defaultFlag;
    private String fullAddress;
}
