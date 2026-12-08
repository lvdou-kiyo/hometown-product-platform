package com.xinxiang.market.domain.enums;

public enum TradeOrderStatus {
    PENDING_PAYMENT("待付款"),
    PAID("待发货"),
    SHIPPED("待收货"),
    COMPLETED("已完成"),
    CANCELLED("已取消");

    private final String label;

    TradeOrderStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
