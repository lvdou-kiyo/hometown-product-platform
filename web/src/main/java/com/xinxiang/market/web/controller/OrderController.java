package com.xinxiang.market.web.controller;

import com.xinxiang.market.common.api.PageResult;
import com.xinxiang.market.common.api.R;
import com.xinxiang.market.common.security.RequireRole;
import com.xinxiang.market.common.security.UserContext;
import com.xinxiang.market.domain.dto.CheckoutRequest;
import com.xinxiang.market.domain.dto.ReviewRequest;
import com.xinxiang.market.domain.vo.OrderVO;
import com.xinxiang.market.service.OrderService;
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
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "06-交易订单")
public class OrderController {
    private final OrderService orderService;

    @GetMapping
    @Operation(summary = "分页查询订单", description = "买家看自己的订单，商家看本店订单，管理员看全部订单")
    public R<PageResult<OrderVO>> page(
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        return R.success(orderService.page(UserContext.require(), page, size, status, keyword));
    }

    @PostMapping
    @RequireRole("CUSTOMER")
    @Audit("CHECKOUT_ORDER")
    @Operation(summary = "提交订单（结算购物车）",
            description = "仅买家。一次只能结算同一店铺的商品，会校验库存并按条件扣减，订单、明细、库存、购物车在同一事务内写入")
    public R<OrderVO> checkout(@Valid @RequestBody CheckoutRequest request) {
        return R.success(orderService.checkout(UserContext.require().getId(), request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询订单详情", description = "只能查看自己参与或本店/全平台的订单")
    public R<OrderVO> detail(@PathVariable Long id) {
        return R.success(orderService.detail(id, UserContext.require()));
    }

    @PostMapping("/{id}/payment")
    @RequireRole("CUSTOMER")
    @Audit("PAY_ORDER")
    @Operation(summary = "模拟支付订单", description = "仅买家。状态从待付款变为待发货，并写入唯一支付记录")
    public R<Void> pay(@PathVariable Long id) {
        orderService.pay(id, UserContext.require().getId());
        return R.success();
    }

    @PutMapping("/{id}/cancel")
    @RequireRole("CUSTOMER")
    @Audit("CANCEL_ORDER")
    @Operation(summary = "取消订单", description = "仅买家，只有待付款订单能取消，取消后回滚库存和销量")
    public R<Void> cancel(@PathVariable Long id) {
        orderService.cancel(id, UserContext.require().getId());
        return R.success();
    }

    @PutMapping("/{id}/confirm")
    @RequireRole("CUSTOMER")
    @Audit("CONFIRM_ORDER")
    @Operation(summary = "确认收货", description = "仅买家，只有已发货订单能确认，确认后订单完成")
    public R<Void> confirm(@PathVariable Long id) {
        orderService.confirm(id, UserContext.require().getId());
        return R.success();
    }

    @PostMapping("/{id}/reviews")
    @RequireRole("CUSTOMER")
    @Audit("REVIEW_PRODUCT")
    @Operation(summary = "提交商品评价", description = "仅买家，订单完成后才能评价，每件商品只能评价一次")
    public R<Void> review(@PathVariable Long id, @Valid @RequestBody ReviewRequest request) {
        orderService.review(id, UserContext.require().getId(), request);
        return R.success();
    }
}
