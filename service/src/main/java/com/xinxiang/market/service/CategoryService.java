package com.xinxiang.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xinxiang.market.common.api.ResultCode;
import com.xinxiang.market.common.exception.BusinessException;
import com.xinxiang.market.domain.dto.CategoryRequest;
import com.xinxiang.market.domain.entity.ProductCategory;
import com.xinxiang.market.mapper.ProductCategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final ProductCategoryMapper categoryMapper;

    public List<ProductCategory> list(boolean includeDisabled) {
        LambdaQueryWrapper<ProductCategory> wrapper = new LambdaQueryWrapper<ProductCategory>()
                .orderByAsc(ProductCategory::getSort)
                .orderByAsc(ProductCategory::getId);
        if (!includeDisabled) {
            wrapper.eq(ProductCategory::getStatus, "ENABLED");
        }
        return categoryMapper.selectList(wrapper);
    }

    public ProductCategory create(CategoryRequest request) {
        assertUnique(request.getName(), null);
        ProductCategory category = new ProductCategory();
        copy(request, category);
        categoryMapper.insert(category);
        return category;
    }

    public ProductCategory update(Long id, CategoryRequest request) {
        ProductCategory category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "分类不存在");
        }
        assertUnique(request.getName(), id);
        copy(request, category);
        categoryMapper.updateById(category);
        return category;
    }

    private void assertUnique(String name, Long excludeId) {
        LambdaQueryWrapper<ProductCategory> wrapper = new LambdaQueryWrapper<ProductCategory>()
                .eq(ProductCategory::getName, name);
        if (excludeId != null) {
            wrapper.ne(ProductCategory::getId, excludeId);
        }
        if (categoryMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "分类名称已存在");
        }
    }

    private void copy(CategoryRequest request, ProductCategory category) {
        category.setName(request.getName().trim());
        category.setIcon(request.getIcon());
        category.setSort(request.getSort() == null ? 0 : request.getSort());
        category.setStatus(request.getStatus() == null ? "ENABLED" : request.getStatus());
    }
}
