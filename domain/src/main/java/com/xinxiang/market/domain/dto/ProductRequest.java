package com.xinxiang.market.domain.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class ProductRequest {
    @NotNull(message = "商品分类不能为空")
    private Long categoryId;
    @NotBlank(message = "商品名称不能为空")
    @Size(max = 80)
    private String name;
    @Size(max = 120)
    private String subtitle;
    @NotBlank(message = "商品介绍不能为空")
    @Size(max = 2000)
    private String description;
    @NotBlank(message = "产地不能为空")
    @Size(max = 80)
    private String origin;
    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格必须大于0")
    private BigDecimal price;
    private BigDecimal originalPrice;
    @NotNull(message = "库存不能为空")
    @Min(value = 0, message = "库存不能小于0")
    private Integer stock;
    @NotBlank(message = "商品主图不能为空")
    private String mainImage;
    @Pattern(regexp = "DRAFT|ON_SALE|OFF_SALE", message = "商品状态不合法")
    private String status = "ON_SALE";
    @Size(max = 6, message = "最多添加6张商品图片")
    private List<String> imageUrls = new ArrayList<>();
}
