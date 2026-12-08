package com.xinxiang.market.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("product_review")
public class ProductReview extends BaseEntity {
    private Long orderId;
    private Long orderItemId;
    private Long productId;
    private Long buyerId;
    private Integer score;
    private String content;
}
