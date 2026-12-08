package com.xinxiang.market.web.controller;

import com.xinxiang.market.common.api.R;
import com.xinxiang.market.common.security.LoginUser;
import com.xinxiang.market.common.security.RequireRole;
import com.xinxiang.market.common.security.UserContext;
import com.xinxiang.market.domain.dto.CategoryRequest;
import com.xinxiang.market.domain.entity.ProductCategory;
import com.xinxiang.market.domain.enums.UserRole;
import com.xinxiang.market.service.CategoryService;
import com.xinxiang.market.web.annotation.Audit;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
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
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Tag(name = "03-商品分类")
public class CategoryController {
    private final CategoryService categoryService;

    @GetMapping
    @Operation(summary = "查询商品分类", description = "公开接口。已停用的分类只有管理员能看到")
    @SecurityRequirements
    public R<List<ProductCategory>> list() {
        LoginUser user = UserContext.get();
        boolean admin = user != null && UserRole.ADMIN.name().equals(user.getRole());
        return R.success(categoryService.list(admin));
    }

    @PostMapping
    @RequireRole("ADMIN")
    @Audit("CREATE_CATEGORY")
    @Operation(summary = "新增商品分类", description = "仅管理员")
    public R<ProductCategory> create(@Valid @RequestBody CategoryRequest request) {
        return R.success(categoryService.create(request));
    }

    @PutMapping("/{id}")
    @RequireRole("ADMIN")
    @Audit("UPDATE_CATEGORY")
    @Operation(summary = "修改商品分类", description = "仅管理员，可改名称、图标和启用状态")
    public R<ProductCategory> update(@PathVariable Long id,
                                      @Valid @RequestBody CategoryRequest request) {
        return R.success(categoryService.update(id, request));
    }
}
