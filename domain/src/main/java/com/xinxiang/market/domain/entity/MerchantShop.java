package com.xinxiang.market.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("merchant_shop")
public class MerchantShop extends BaseEntity {
    private Long sellerId;
    private String name;
    private String description;
    private String logo;
    private String location;
    private String status;
    private String auditRemark;
}
