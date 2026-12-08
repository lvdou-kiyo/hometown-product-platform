package com.xinxiang.market.web.controller;

import com.xinxiang.market.common.api.PageResult;
import com.xinxiang.market.common.api.R;
import com.xinxiang.market.common.security.LoginUser;
import com.xinxiang.market.common.security.UserContext;
import com.xinxiang.market.domain.vo.ProductVO;
import com.xinxiang.market.domain.vo.ReviewVO;
import com.xinxiang.market.service.OrderService;
import com.xinxiang.market.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.util.List;

@Validated
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "02-家乡商品")
public class ProductController {
    private final ProductService productService;
    private final OrderService orderService;

    @GetMapping
    @Operation(summary = "分页查询在售商品",
            description = "公开接口。支持分类、关键词、排序（new / price-asc / price-desc / sales），默认每页 12 条")
    @SecurityRequirements
    public R<PageResult<ProductVO>> page(
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "12") @Min(1) @Max(100) int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "new") String sort) {
        return R.success(productService.pagePublic(page, size, categoryId, keyword, sort));
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询商品详情", description = "公开接口。已下架商品只有本店商家或管理员能看到")
    @SecurityRequirements
    public R<ProductVO> detail(@PathVariable Long id) {
        LoginUser user = UserContext.get();
        return R.success(productService.detail(id,
                user == null ? null : user.getId(),
                user == null ? null : user.getRole()));
    }

    @GetMapping("/{id}/reviews")
    @Operation(summary = "查询商品评价列表", description = "公开接口，按时间倒序返回该商品的所有评价")
    @SecurityRequirements
    public R<List<ReviewVO>> reviews(@PathVariable Long id) {
        return R.success(orderService.productReviews(id));
    }
}
