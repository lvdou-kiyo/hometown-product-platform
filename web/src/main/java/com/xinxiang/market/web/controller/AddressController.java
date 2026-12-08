package com.xinxiang.market.web.controller;

import com.xinxiang.market.common.api.R;
import com.xinxiang.market.common.security.RequireRole;
import com.xinxiang.market.common.security.UserContext;
import com.xinxiang.market.domain.dto.AddressRequest;
import com.xinxiang.market.domain.vo.AddressVO;
import com.xinxiang.market.service.AddressService;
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
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
@RequireRole("CUSTOMER")
@Tag(name = "05-收货地址")
public class AddressController {
    private final AddressService addressService;

    @GetMapping
    @Operation(summary = "查询我的收货地址", description = "仅买家，返回默认地址在前")
    public R<List<AddressVO>> list() {
        return R.success(addressService.list(UserContext.require().getId()));
    }

    @PostMapping
    @Operation(summary = "新增收货地址", description = "仅买家，第一条地址会自动设为默认")
    public R<AddressVO> create(@Valid @RequestBody AddressRequest request) {
        return R.success(addressService.create(UserContext.require().getId(), request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "修改收货地址", description = "仅买家，且只能改自己的地址")
    public R<AddressVO> update(@PathVariable Long id,
                                @Valid @RequestBody AddressRequest request) {
        return R.success(addressService.update(id, UserContext.require().getId(), request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除收货地址", description = "仅买家，且只能删自己的地址")
    public R<Void> delete(@PathVariable Long id) {
        addressService.delete(id, UserContext.require().getId());
        return R.success();
    }
}
