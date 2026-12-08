package com.xinxiang.market.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NotificationVO {
    private Long id;
    private String title;
    private String content;
    private String type;
    private Boolean read;
    private Long relatedId;
    private LocalDateTime createdAt;
}
