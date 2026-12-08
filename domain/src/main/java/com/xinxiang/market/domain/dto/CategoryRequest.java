package com.xinxiang.market.domain.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@Data
public class CategoryRequest {
    @NotBlank(message = "分类名称不能为空")
    @Size(max = 40)
    private String name;
    @Size(max = 64)
    private String icon;
    private Integer sort = 0;
    @Pattern(regexp = "ENABLED|DISABLED", message = "分类状态不合法")
    private String status = "ENABLED";
}
