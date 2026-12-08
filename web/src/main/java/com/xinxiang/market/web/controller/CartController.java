package com.xinxiang.market.web.controller;

import com.xinxiang.market.common.api.R;
import com.xinxiang.market.common.security.RequireRole;
import com.xinxiang.market.common.security.UserContext;
import com.xinxiang.market.domain.dto.CartRequest;
import com.xinxiang.market.domain.dto.CartUpdateRequest;
import com.xinxiang.market.domain.vo.CartItemVO;
import com.xinxiang.market.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@RequireRole("CUSTOMER")
@Tag(name = "04-购物车")
public class CartController {
    private final CartService cartService;

    @GetMapping
    @Operation(summary = "查看购物车", description = "仅买家，按店铺分组返回")
    public R<List<CartItemVO>> list() {
        return R.success(cartService.list(UserContext.require().getId()));
    }

    @PostMapping
    @Operation(summary = "加入购物车", description = "仅买家，同一商品重复加入会累加数量")
    public R<Void> add(@Valid @RequestBody CartRequest request) {
        cartService.add(UserContext.require().getId(), request);
        return R.success();
    }

    @PutMapping("/{id}")
    @Operation(summary = "修改购物车商品数量", description = "仅买家，只能改自己的购物车记录")
    public R<Void> update(@PathVariable Long id,
                           @Valid @RequestBody CartUpdateRequest request) {
        cartService.update(id, UserContext.require().getId(), request.getQuantity());
        return R.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "移出购物车", description = "仅买家，只能删自己的购物车记录")
    public R<Void> remove(@PathVariable Long id) {
        cartService.remove(id, UserContext.require().getId());
        return R.success();
    }
}
