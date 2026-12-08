package com.xinxiang.market.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("trade_order")
public class TradeOrder extends BaseEntity {
    private String orderNo;
    private Long buyerId;
    private Long shopId;
    private BigDecimal totalAmount;
    private String status;
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;
    private String remark;
    private String trackingNo;
    private LocalDateTime paymentTime;
    private LocalDateTime shippingTime;
    private LocalDateTime completedAt;
    private LocalDateTime cancelledAt;
}
