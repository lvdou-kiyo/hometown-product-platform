package com.xinxiang.market.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class OrderVO {
    private Long id;
    private String orderNo;
    private Long buyerId;
    private String buyerName;
    private Long shopId;
    private String shopName;
    private BigDecimal totalAmount;
    private String status;
    private String statusLabel;
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;
    private String remark;
    private String trackingNo;
    private LocalDateTime createdAt;
    private LocalDateTime paymentTime;
    private LocalDateTime shippingTime;
    private LocalDateTime completedAt;
    private List<OrderItemVO> items = new ArrayList<>();
    private Boolean canPay;
    private Boolean canCancel;
    private Boolean canShip;
    private Boolean canConfirm;
    private Boolean canReview;
}
