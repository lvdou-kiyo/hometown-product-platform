package com.xinxiang.market.web.controller;

import com.xinxiang.market.common.api.PageResult;
import com.xinxiang.market.common.api.R;
import com.xinxiang.market.common.security.RequireRole;
import com.xinxiang.market.common.security.UserContext;
import com.xinxiang.market.domain.dto.ShopStatusRequest;
import com.xinxiang.market.domain.dto.UserStatusRequest;
import com.xinxiang.market.domain.entity.MerchantShop;
import com.xinxiang.market.domain.vo.DashboardVO;
import com.xinxiang.market.domain.vo.OrderVO;
import com.xinxiang.market.domain.vo.UserVO;
import com.xinxiang.market.service.DashboardService;
import com.xinxiang.market.service.OrderService;
import com.xinxiang.market.service.ShopService;
import com.xinxiang.market.service.UserService;
import com.xinxiang.market.web.annotation.Audit;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.util.List;

@Validated
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@RequireRole("ADMIN")
@Tag(name = "08-平台管理")
public class AdminController {
    private final DashboardService dashboardService;
    private final OrderService orderService;
    private final UserService userService;
    private final ShopService shopService;

    @GetMapping("/dashboard")
    @Operation(summary = "管理端数据看板",
            description = "仅管理员。返回商品数、订单数、待发货数、已完成数、有效交易额和订单状态分布")
    public R<DashboardVO> dashboard() {
        return R.success(dashboardService.adminDashboard());
    }

    @GetMapping("/orders")
    @Operation(summary = "查询平台全部订单", description = "仅管理员，支持状态和关键词筛选")
    public R<PageResult<OrderVO>> orders(
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        return R.success(orderService.page(UserContext.require(), page, size, status, keyword));
    }

    @GetMapping("/users")
    @Operation(summary = "查询用户列表", description = "仅管理员，支持关键词、角色、状态筛选")
    public R<PageResult<UserVO>> users(
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status) {
        return R.success(userService.pageAdmin(page, size, keyword, role, status));
    }

    @PutMapping("/users/{id}/status")
    @Audit("CHANGE_USER_STATUS")
    @Operation(summary = "启用或禁用用户", description = "仅管理员，status 传 ACTIVE 或 DISABLED，会写审计日志")
    public R<Void> changeUserStatus(@PathVariable Long id,
                                     @Valid @RequestBody UserStatusRequest request) {
        userService.changeStatus(id, request.getStatus(), UserContext.require().getId());
        return R.success();
    }

    @GetMapping("/shops")
    @Operation(summary = "查询商家列表", description = "仅管理员，可按审核状态筛选")
    public R<List<MerchantShop>> shops(@RequestParam(required = false) String status) {
        return R.success(shopService.list(status));
    }

    @PutMapping("/shops/{id}/status")
    @Audit("AUDIT_SHOP")
    @Operation(summary = "审核商家入驻", description = "仅管理员，status 传 APPROVED 或 REJECTED，可填写审核备注")
    public R<Void> auditShop(@PathVariable Long id,
                              @Valid @RequestBody ShopStatusRequest request) {
        shopService.changeStatus(id, request.getStatus(), request.getRemark());
        return R.success();
    }
}
