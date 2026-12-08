package com.xinxiang.market.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Data
public class DashboardVO {
    private long totalProducts;
    private long onSaleProducts;
    private long totalOrders;
    private long pendingPayment;
    private long paidOrders;
    private long shippedOrders;
    private long completedOrders;
    private BigDecimal totalSales = BigDecimal.ZERO;
    private Map<String, Long> statusDistribution = new LinkedHashMap<>();
    private List<ProductVO> recentProducts = new ArrayList<>();
    private List<OrderVO> recentOrders = new ArrayList<>();
}
