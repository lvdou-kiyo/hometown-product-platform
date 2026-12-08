package com.xinxiang.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.xinxiang.market.common.api.PageResult;
import com.xinxiang.market.common.api.ResultCode;
import com.xinxiang.market.common.exception.BusinessException;
import com.xinxiang.market.domain.dto.ProductRequest;
import com.xinxiang.market.domain.entity.MerchantShop;
import com.xinxiang.market.domain.entity.Product;
import com.xinxiang.market.domain.entity.ProductCategory;
import com.xinxiang.market.domain.entity.ProductImage;
import com.xinxiang.market.domain.vo.ProductVO;
import com.xinxiang.market.mapper.MerchantShopMapper;
import com.xinxiang.market.mapper.ProductCategoryMapper;
import com.xinxiang.market.mapper.ProductImageMapper;
import com.xinxiang.market.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductMapper productMapper;
    private final ProductImageMapper imageMapper;
    private final ProductCategoryMapper categoryMapper;
    private final MerchantShopMapper shopMapper;

    public PageResult<ProductVO> pagePublic(int page, int size, Long categoryId,
                                             String keyword, String sort) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, "ON_SALE");
        applySearch(wrapper, categoryId, keyword);
        if ("priceAsc".equals(sort)) {
            wrapper.orderByAsc(Product::getPrice);
        } else if ("priceDesc".equals(sort)) {
            wrapper.orderByDesc(Product::getPrice);
        } else if ("sales".equals(sort)) {
            wrapper.orderByDesc(Product::getSales);
        } else {
            wrapper.orderByDesc(Product::getCreatedAt);
        }
        return page(wrapper, page, size);
    }

    public PageResult<ProductVO> pageSeller(Long sellerId, int page, int size,
                                             String keyword, String status) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .eq(Product::getSellerId, sellerId);
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Product::getName, keyword);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(Product::getStatus, status);
        }
        wrapper.orderByDesc(Product::getCreatedAt);
        return page(wrapper, page, size);
    }

    public ProductVO detail(Long id, Long userId, String role) {
        Product product = require(id);
        boolean owner = product.getSellerId().equals(userId);
        if (!"ON_SALE".equals(product.getStatus()) && !owner && !"ADMIN".equals(role)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "商品已下架");
        }
        return convertList(Collections.singletonList(product)).get(0);
    }

    public Product requireOnSale(Long id) {
        Product product = require(id);
        if (!"ON_SALE".equals(product.getStatus())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "商品已下架");
        }
        return product;
    }

    public Product require(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "商品不存在");
        }
        return product;
    }

    public MerchantShop sellerShop(Long sellerId) {
        MerchantShop shop = shopMapper.selectOne(new LambdaQueryWrapper<MerchantShop>()
                .eq(MerchantShop::getSellerId, sellerId)
                .eq(MerchantShop::getStatus, "APPROVED")
                .last("LIMIT 1"));
        if (shop == null) {
            throw new BusinessException(ResultCode.FORBIDDEN, "商家尚未通过审核");
        }
        return shop;
    }

    @Transactional
    public ProductVO create(Long sellerId, ProductRequest request) {
        MerchantShop shop = sellerShop(sellerId);
        requireCategory(request.getCategoryId());
        Product product = new Product();
        product.setShopId(shop.getId());
        product.setSellerId(sellerId);
        copy(request, product);
        product.setSales(0);
        productMapper.insert(product);
        saveImages(product.getId(), request);
        return convertList(Collections.singletonList(product)).get(0);
    }

    @Transactional
    public ProductVO update(Long id, Long sellerId, ProductRequest request) {
        Product product = require(id);
        if (!sellerId.equals(product.getSellerId())) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        requireCategory(request.getCategoryId());
        copy(request, product);
        productMapper.updateById(product);
        imageMapper.delete(new LambdaQueryWrapper<ProductImage>()
                .eq(ProductImage::getProductId, id));
        saveImages(id, request);
        return convertList(Collections.singletonList(product)).get(0);
    }

    public void changeStatus(Long id, Long sellerId, String status) {
        Product product = require(id);
        if (!sellerId.equals(product.getSellerId())) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        if (!"DRAFT".equals(status) && !"ON_SALE".equals(status) && !"OFF_SALE".equals(status)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "商品状态不合法");
        }
        product.setStatus(status);
        productMapper.updateById(product);
    }

    public void decreaseStock(Long productId, int quantity) {
        int affected = productMapper.update(null, new LambdaUpdateWrapper<Product>()
                .eq(Product::getId, productId)
                .eq(Product::getStatus, "ON_SALE")
                .ge(Product::getStock, quantity)
                .setSql("stock = stock - " + quantity)
                .setSql("sales = sales + " + quantity));
        if (affected == 0) {
            throw new BusinessException(ResultCode.CONFLICT, "商品库存不足或已下架");
        }
    }

    public void restoreStock(Long productId, int quantity) {
        productMapper.update(null, new LambdaUpdateWrapper<Product>()
                .eq(Product::getId, productId)
                .setSql("stock = stock + " + quantity)
                .setSql("sales = GREATEST(sales - " + quantity + ", 0)"));
    }

    public List<ProductVO> recent(int limit) {
        List<Product> products = productMapper.selectList(new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, "ON_SALE")
                .orderByDesc(Product::getCreatedAt)
                .last("LIMIT " + Math.max(1, limit)));
        return convertList(products);
    }

    public List<ProductVO> recentSeller(Long sellerId, int limit) {
        List<Product> products = productMapper.selectList(new LambdaQueryWrapper<Product>()
                .eq(Product::getSellerId, sellerId)
                .eq(Product::getStatus, "ON_SALE")
                .orderByDesc(Product::getCreatedAt)
                .last("LIMIT " + Math.max(1, limit)));
        return convertList(products);
    }

    public long countSellerProducts(Long sellerId) {
        return productMapper.selectCount(new LambdaQueryWrapper<Product>()
                .eq(Product::getSellerId, sellerId));
    }

    public long countSellerOnSale(Long sellerId) {
        return productMapper.selectCount(new LambdaQueryWrapper<Product>()
                .eq(Product::getSellerId, sellerId)
                .eq(Product::getStatus, "ON_SALE"));
    }

    private PageResult<ProductVO> page(LambdaQueryWrapper<Product> wrapper, int page, int size) {
        PageHelper.startPage(page, size);
        List<Product> products = productMapper.selectList(wrapper);
        PageInfo<Product> info = new PageInfo<>(products);
        return new PageResult<>(convertList(products), info.getTotal(), page, size);
    }

    private List<ProductVO> convertList(List<Product> products) {
        if (products.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> ids = products.stream().map(Product::getId).collect(Collectors.toList());
        List<Long> shopIds = products.stream().map(Product::getShopId).distinct().collect(Collectors.toList());
        List<Long> categoryIds = products.stream().map(Product::getCategoryId).distinct().collect(Collectors.toList());
        Map<Long, MerchantShop> shops = shopMapper.selectBatchIds(shopIds).stream()
                .collect(Collectors.toMap(MerchantShop::getId, Function.identity()));
        Map<Long, ProductCategory> categories = categoryMapper.selectBatchIds(categoryIds).stream()
                .collect(Collectors.toMap(ProductCategory::getId, Function.identity()));
        Map<Long, List<String>> images = imageMapper.selectList(new LambdaQueryWrapper<ProductImage>()
                        .in(ProductImage::getProductId, ids)
                        .orderByAsc(ProductImage::getSort))
                .stream().collect(Collectors.groupingBy(ProductImage::getProductId,
                        Collectors.mapping(ProductImage::getUrl, Collectors.toList())));
        List<ProductVO> result = new ArrayList<>();
        for (Product product : products) {
            ProductVO vo = new ProductVO();
            vo.setId(product.getId());
            vo.setShopId(product.getShopId());
            MerchantShop shop = shops.get(product.getShopId());
            vo.setShopName(shop == null ? "-" : shop.getName());
            vo.setSellerId(product.getSellerId());
            vo.setCategoryId(product.getCategoryId());
            ProductCategory category = categories.get(product.getCategoryId());
            vo.setCategoryName(category == null ? "-" : category.getName());
            vo.setName(product.getName());
            vo.setSubtitle(product.getSubtitle());
            vo.setDescription(product.getDescription());
            vo.setOrigin(product.getOrigin());
            vo.setPrice(product.getPrice());
            vo.setOriginalPrice(product.getOriginalPrice());
            vo.setStock(product.getStock());
            vo.setSales(product.getSales());
            vo.setMainImage(product.getMainImage());
            vo.setStatus(product.getStatus());
            vo.setStatusLabel(statusLabel(product.getStatus()));
            vo.setImages(images.getOrDefault(product.getId(), Collections.emptyList()));
            vo.setCreatedAt(product.getCreatedAt());
            result.add(vo);
        }
        return result;
    }

    private void saveImages(Long productId, ProductRequest request) {
        List<String> urls = new ArrayList<>();
        if (StringUtils.hasText(request.getMainImage())) {
            urls.add(request.getMainImage());
        }
        if (request.getImageUrls() != null) {
            urls.addAll(request.getImageUrls());
        }
        int sort = 0;
        for (String url : urls.stream().filter(StringUtils::hasText).distinct().collect(Collectors.toList())) {
            ProductImage image = new ProductImage();
            image.setProductId(productId);
            image.setUrl(url.trim());
            image.setSort(sort++);
            imageMapper.insert(image);
        }
    }

    private void copy(ProductRequest request, Product product) {
        product.setCategoryId(request.getCategoryId());
        product.setName(request.getName().trim());
        product.setSubtitle(request.getSubtitle());
        product.setDescription(request.getDescription().trim());
        product.setOrigin(request.getOrigin().trim());
        product.setPrice(request.getPrice());
        product.setOriginalPrice(request.getOriginalPrice());
        product.setStock(request.getStock());
        product.setMainImage(request.getMainImage());
        product.setStatus(request.getStatus() == null ? "ON_SALE" : request.getStatus());
    }

    private void requireCategory(Long id) {
        ProductCategory category = categoryMapper.selectById(id);
        if (category == null || !"ENABLED".equals(category.getStatus())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "商品分类不可用");
        }
    }

    private void applySearch(LambdaQueryWrapper<Product> wrapper, Long categoryId, String keyword) {
        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(q -> q.like(Product::getName, keyword)
                    .or().like(Product::getOrigin, keyword)
                    .or().like(Product::getSubtitle, keyword));
        }
    }

    private String statusLabel(String status) {
        if ("ON_SALE".equals(status)) return "在售";
        if ("OFF_SALE".equals(status)) return "已下架";
        return "草稿";
    }
}
