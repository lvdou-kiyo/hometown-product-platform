package com.xinxiang.market.domain.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
public class ReviewRequest {
    @NotNull(message = "订单明细不能为空")
    private Long orderItemId;
    @NotNull(message = "评分不能为空")
    @Min(1)
    @Max(5)
    private Integer score;
    @Size(max = 500)
    private String content;
}
