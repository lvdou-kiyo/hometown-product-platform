package com.xinxiang.market.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class ProductVO {
    private Long id;
    private Long shopId;
    private String shopName;
    private Long sellerId;
    private Long categoryId;
    private String categoryName;
    private String name;
    private String subtitle;
    private String description;
    private String origin;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer stock;
    private Integer sales;
    private String mainImage;
    private String status;
    private String statusLabel;
    private List<String> images = new ArrayList<>();
    private LocalDateTime createdAt;
}
