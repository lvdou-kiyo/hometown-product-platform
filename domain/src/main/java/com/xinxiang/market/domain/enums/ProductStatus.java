package com.xinxiang.market.domain.enums;

public enum ProductStatus {
    DRAFT("草稿"),
    ON_SALE("在售"),
    OFF_SALE("已下架");

    private final String label;

    ProductStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
