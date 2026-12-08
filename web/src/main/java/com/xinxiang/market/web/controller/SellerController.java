package com.xinxiang.market.web.controller;

import com.xinxiang.market.common.api.PageResult;
import com.xinxiang.market.common.api.R;
import com.xinxiang.market.common.security.RequireRole;
import com.xinxiang.market.common.security.UserContext;
import com.xinxiang.market.domain.dto.ProductRequest;
import com.xinxiang.market.domain.dto.ProductStatusRequest;
import com.xinxiang.market.domain.dto.ShipRequest;
import com.xinxiang.market.domain.entity.MerchantShop;
import com.xinxiang.market.domain.vo.DashboardVO;
import com.xinxiang.market.domain.vo.OrderVO;
import com.xinxiang.market.domain.vo.ProductVO;
import com.xinxiang.market.service.DashboardService;
import com.xinxiang.market.service.OrderService;
import com.xinxiang.market.service.ProductService;
import com.xinxiang.market.service.ShopService;
import com.xinxiang.market.web.annotation.Audit;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

@Validated
@RestController
@RequestMapping("/api/seller")
@RequiredArgsConstructor
@RequireRole("SELLER")
@Tag(name = "07-商家中心")
public class SellerController {
    private final ProductService productService;
    private final OrderService orderService;
    private final ShopService shopService;
    private final DashboardService dashboardService;

    @GetMapping("/dashboard")
    @Operation(summary = "商家数据看板", description = "仅商家，返回本店商品数、订单数、待发货数、成交额等")
    public R<DashboardVO> dashboard() {
        return R.success(dashboardService.sellerDashboard(UserContext.require().getId()));
    }

    @GetMapping("/shop")
    @Operation(summary = "查询我的店铺信息", description = "仅商家，返回已通过审核的店铺资料")
    public R<MerchantShop> shop() {
        return R.success(shopService.sellerShop(UserContext.require().getId()));
    }

    @GetMapping("/products")
    @Operation(summary = "分页查询本店商品", description = "仅商家，支持关键词和上下架状态筛选")
    public R<PageResult<ProductVO>> products(
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status) {
        return R.success(productService.pageSeller(UserContext.require().getId(),
                page, size, keyword, status));
    }

    @PostMapping("/products")
    @Audit("CREATE_PRODUCT")
    @Operation(summary = "发布商品", description = "仅商家，需要先通过入驻审核，图片走本地资源路径")
    public R<ProductVO> createProduct(@Valid @RequestBody ProductRequest request) {
        return R.success(productService.create(UserContext.require().getId(), request));
    }

    @PutMapping("/products/{id}")
    @Audit("UPDATE_PRODUCT")
    @Operation(summary = "修改商品信息", description = "仅商家，只能改本店商品")
    public R<ProductVO> updateProduct(@PathVariable Long id,
                                       @Valid @RequestBody ProductRequest request) {
        return R.success(productService.update(id, UserContext.require().getId(), request));
    }

    @PutMapping("/products/{id}/status")
    @Audit("CHANGE_PRODUCT_STATUS")
    @Operation(summary = "上架或下架商品", description = "仅商家，status 传 ON_SALE 或 OFF_SHELF")
    public R<Void> changeProductStatus(@PathVariable Long id,
                                        @Valid @RequestBody ProductStatusRequest request) {
        productService.changeStatus(id, UserContext.require().getId(), request.getStatus());
        return R.success();
    }

    @GetMapping("/orders")
    @Operation(summary = "分页查询本店订单", description = "仅商家，只能看到自己店铺的订单")
    public R<PageResult<OrderVO>> orders(
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(required = false) String status) {
        return R.success(orderService.page(UserContext.require(), page, size, status, null));
    }

    @PutMapping("/orders/{id}/ship")
    @Audit("SHIP_ORDER")
    @Operation(summary = "订单发货", description = "仅商家，只有待发货订单能发货，需要填写物流单号")
    public R<Void> ship(@PathVariable Long id, @Valid @RequestBody ShipRequest request) {
        orderService.ship(id, UserContext.require().getId(), request.getTrackingNo());
        return R.success();
    }
}
