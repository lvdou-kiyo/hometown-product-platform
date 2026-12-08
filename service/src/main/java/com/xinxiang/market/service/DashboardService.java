package com.xinxiang.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xinxiang.market.domain.entity.MerchantShop;
import com.xinxiang.market.domain.entity.Product;
import com.xinxiang.market.domain.entity.TradeOrder;
import com.xinxiang.market.domain.enums.TradeOrderStatus;
import com.xinxiang.market.domain.vo.DashboardVO;
import com.xinxiang.market.mapper.ProductMapper;
import com.xinxiang.market.mapper.TradeOrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {
    private final ProductMapper productMapper;
    private final TradeOrderMapper orderMapper;
    private final ProductService productService;
    private final OrderService orderService;

    public DashboardVO adminDashboard() {
        DashboardVO dashboard = new DashboardVO();
        dashboard.setTotalProducts(productMapper.selectCount(new LambdaQueryWrapper<>()));
        dashboard.setOnSaleProducts(productMapper.selectCount(new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, "ON_SALE")));
        dashboard.setTotalOrders(orderMapper.selectCount(new LambdaQueryWrapper<>()));
        for (TradeOrderStatus status : TradeOrderStatus.values()) {
            long count = orderMapper.selectCount(new LambdaQueryWrapper<TradeOrder>()
                    .eq(TradeOrder::getStatus, status.name()));
            if (status == TradeOrderStatus.PENDING_PAYMENT) dashboard.setPendingPayment(count);
            if (status == TradeOrderStatus.PAID) dashboard.setPaidOrders(count);
            if (status == TradeOrderStatus.SHIPPED) dashboard.setShippedOrders(count);
            if (status == TradeOrderStatus.COMPLETED) dashboard.setCompletedOrders(count);
        }
        BigDecimal sales = productMapper.totalSales();
        dashboard.setTotalSales(sales == null ? BigDecimal.ZERO : sales);
        Map<String, Long> distribution = new LinkedHashMap<>();
        for (TradeOrderStatus status : TradeOrderStatus.values()) {
            distribution.put(status.name(), orderMapper.selectCount(new LambdaQueryWrapper<TradeOrder>()
                    .eq(TradeOrder::getStatus, status.name())));
        }
        dashboard.setStatusDistribution(distribution);
        dashboard.setRecentProducts(productService.recent(6));
        dashboard.setRecentOrders(orderService.recent(6));
        return dashboard;
    }

    public DashboardVO sellerDashboard(Long sellerId) {
        MerchantShop shop = productService.sellerShop(sellerId);
        DashboardVO dashboard = new DashboardVO();
        dashboard.setTotalProducts(productMapper.selectCount(new LambdaQueryWrapper<Product>()
                .eq(Product::getSellerId, sellerId)));
        dashboard.setOnSaleProducts(productMapper.selectCount(new LambdaQueryWrapper<Product>()
                .eq(Product::getSellerId, sellerId)
                .eq(Product::getStatus, "ON_SALE")));
        dashboard.setTotalOrders(orderMapper.selectCount(new LambdaQueryWrapper<TradeOrder>()
                .eq(TradeOrder::getShopId, shop.getId())));
        for (TradeOrderStatus status : TradeOrderStatus.values()) {
            long count = orderMapper.selectCount(new LambdaQueryWrapper<TradeOrder>()
                    .eq(TradeOrder::getShopId, shop.getId())
                    .eq(TradeOrder::getStatus, status.name()));
            if (status == TradeOrderStatus.PENDING_PAYMENT) dashboard.setPendingPayment(count);
            if (status == TradeOrderStatus.PAID) dashboard.setPaidOrders(count);
            if (status == TradeOrderStatus.SHIPPED) dashboard.setShippedOrders(count);
            if (status == TradeOrderStatus.COMPLETED) dashboard.setCompletedOrders(count);
        }
        Map<String, Long> distribution = new LinkedHashMap<>();
        for (TradeOrderStatus status : TradeOrderStatus.values()) {
            distribution.put(status.name(), orderMapper.selectCount(new LambdaQueryWrapper<TradeOrder>()
                    .eq(TradeOrder::getShopId, shop.getId())
                    .eq(TradeOrder::getStatus, status.name())));
        }
        dashboard.setStatusDistribution(distribution);
        dashboard.setRecentProducts(productService.recentSeller(sellerId, 6));
        return dashboard;
    }
}
