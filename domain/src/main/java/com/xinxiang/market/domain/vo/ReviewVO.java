package com.xinxiang.market.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReviewVO {
    private Long id;
    private Long productId;
    private String buyerName;
    private Integer score;
    private String content;
    private LocalDateTime createdAt;
}
