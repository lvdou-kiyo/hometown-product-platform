package com.xinxiang.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.xinxiang.market.common.api.PageResult;
import com.xinxiang.market.common.api.ResultCode;
import com.xinxiang.market.common.exception.BusinessException;
import com.xinxiang.market.common.security.LoginUser;
import com.xinxiang.market.common.util.OrderNoGenerator;
import com.xinxiang.market.domain.dto.CheckoutRequest;
import com.xinxiang.market.domain.dto.ReviewRequest;
import com.xinxiang.market.domain.entity.CartItem;
import com.xinxiang.market.domain.entity.MerchantShop;
import com.xinxiang.market.domain.entity.OrderItem;
import com.xinxiang.market.domain.entity.PaymentRecord;
import com.xinxiang.market.domain.entity.Product;
import com.xinxiang.market.domain.entity.ProductReview;
import com.xinxiang.market.domain.entity.TradeOrder;
import com.xinxiang.market.domain.entity.UserAddress;
import com.xinxiang.market.domain.entity.UserEntity;
import com.xinxiang.market.domain.enums.TradeOrderStatus;
import com.xinxiang.market.domain.enums.UserRole;
import com.xinxiang.market.domain.vo.OrderItemVO;
import com.xinxiang.market.domain.vo.OrderVO;
import com.xinxiang.market.domain.vo.ReviewVO;
import com.xinxiang.market.mapper.MerchantShopMapper;
import com.xinxiang.market.mapper.OrderItemMapper;
import com.xinxiang.market.mapper.PaymentRecordMapper;
import com.xinxiang.market.mapper.ProductReviewMapper;
import com.xinxiang.market.mapper.TradeOrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {
    private static final Set<String> VALID_STATUSES = Arrays.stream(TradeOrderStatus.values())
            .map(Enum::name).collect(Collectors.toSet());
    private final TradeOrderMapper orderMapper;
    private final OrderItemMapper itemMapper;
    private final PaymentRecordMapper paymentMapper;
    private final ProductReviewMapper reviewMapper;
    private final MerchantShopMapper shopMapper;
    private final ProductService productService;
    private final CartService cartService;
    private final AddressService addressService;
    private final UserService userService;
    private final NotificationService notificationService;

    @Transactional
    public OrderVO checkout(Long buyerId, CheckoutRequest request) {
        List<CartItem> cartItems = cartService.selected(buyerId, request.getCartItemIds());
        UserAddress address = addressService.requireOwned(request.getAddressId(), buyerId);
        List<Product> products = cartItems.stream()
                .map(item -> productService.require(item.getProductId()))
                .collect(Collectors.toList());
        long shopCount = products.stream().map(Product::getShopId).distinct().count();
        if (shopCount != 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "一次只能结算同一店铺的商品");
        }

        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < cartItems.size(); i++) {
            total = total.add(products.get(i).getPrice()
                    .multiply(BigDecimal.valueOf(cartItems.get(i).getQuantity())));
        }

        TradeOrder order = new TradeOrder();
        order.setOrderNo(OrderNoGenerator.next());
        order.setBuyerId(buyerId);
        order.setShopId(products.get(0).getShopId());
        order.setTotalAmount(total);
        order.setStatus(TradeOrderStatus.PENDING_PAYMENT.name());
        order.setReceiverName(address.getReceiverName());
        order.setReceiverPhone(address.getPhone());
        order.setReceiverAddress(address.getProvince() + address.getCity()
                + address.getDistrict() + address.getDetail());
        order.setRemark(request.getRemark());
        orderMapper.insert(order);

        for (int i = 0; i < cartItems.size(); i++) {
            CartItem cart = cartItems.get(i);
            Product product = products.get(i);
            productService.decreaseStock(product.getId(), cart.getQuantity());
            OrderItem item = new OrderItem();
            item.setOrderId(order.getId());
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setProductImage(product.getMainImage());
            item.setPrice(product.getPrice());
            item.setQuantity(cart.getQuantity());
            item.setSubtotal(product.getPrice().multiply(BigDecimal.valueOf(cart.getQuantity())));
            itemMapper.insert(item);
        }
        cartService.removeItems(buyerId, request.getCartItemIds());

        MerchantShop shop = shopMapper.selectById(order.getShopId());
        if (shop != null) {
            notificationService.send(shop.getSellerId(), "收到新订单",
                    "订单 " + order.getOrderNo() + " 等待买家付款。", "ORDER", order.getId());
        }
        notificationService.send(buyerId, "订单创建成功",
                "订单 " + order.getOrderNo() + " 已创建，请及时付款。", "ORDER", order.getId());
        return detail(order.getId(), new LoginUser(buyerId, null, UserRole.CUSTOMER.name(), null));
    }

    public PageResult<OrderVO> page(LoginUser user, int page, int size, String status, String keyword) {
        LambdaQueryWrapper<TradeOrder> wrapper = new LambdaQueryWrapper<>();
        if (UserRole.CUSTOMER.name().equals(user.getRole())) {
            wrapper.eq(TradeOrder::getBuyerId, user.getId());
        } else if (UserRole.SELLER.name().equals(user.getRole())) {
            MerchantShop shop = productService.sellerShop(user.getId());
            wrapper.eq(TradeOrder::getShopId, shop.getId());
        }
        if (StringUtils.hasText(status)) {
            if (!VALID_STATUSES.contains(status)) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "订单状态不合法");
            }
            wrapper.eq(TradeOrder::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(q -> q.like(TradeOrder::getOrderNo, keyword)
                    .or().like(TradeOrder::getReceiverName, keyword));
        }
        PageHelper.startPage(page, size);
        List<TradeOrder> orders = orderMapper.selectList(wrapper.orderByDesc(TradeOrder::getCreatedAt));
        PageInfo<TradeOrder> info = new PageInfo<>(orders);
        return new PageResult<>(convertList(orders, user), info.getTotal(), page, size);
    }

    public OrderVO detail(Long id, LoginUser viewer) {
        TradeOrder order = require(id);
        boolean allowed = UserRole.ADMIN.name().equals(viewer.getRole())
                || order.getBuyerId().equals(viewer.getId());
        if (UserRole.SELLER.name().equals(viewer.getRole())) {
            MerchantShop shop = productService.sellerShop(viewer.getId());
            allowed = shop.getId().equals(order.getShopId());
        }
        if (!allowed) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        return convertList(Collections.singletonList(order), viewer).get(0);
    }

    @Transactional
    public void pay(Long id, Long buyerId) {
        TradeOrder order = require(id);
        if (!buyerId.equals(order.getBuyerId())) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        int affected = orderMapper.update(null, new LambdaUpdateWrapper<TradeOrder>()
                .eq(TradeOrder::getId, id)
                .eq(TradeOrder::getBuyerId, buyerId)
                .eq(TradeOrder::getStatus, TradeOrderStatus.PENDING_PAYMENT.name())
                .set(TradeOrder::getStatus, TradeOrderStatus.PAID.name())
                .set(TradeOrder::getPaymentTime, LocalDateTime.now()));
        if (affected == 0) {
            throw new BusinessException(ResultCode.CONFLICT, "订单状态不允许付款");
        }
        PaymentRecord payment = new PaymentRecord();
        payment.setOrderId(id);
        payment.setPaymentNo("PAY" + System.currentTimeMillis());
        payment.setAmount(order.getTotalAmount());
        payment.setStatus("SUCCESS");
        payment.setPaidAt(LocalDateTime.now());
        paymentMapper.insert(payment);
        MerchantShop shop = shopMapper.selectById(order.getShopId());
        if (shop != null) {
            notificationService.send(shop.getSellerId(), "买家已付款",
                    "订单 " + order.getOrderNo() + " 已付款，请及时发货。", "PAY", id);
        }
    }

    @Transactional
    public void cancel(Long id, Long buyerId) {
        TradeOrder order = require(id);
        if (!buyerId.equals(order.getBuyerId())) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        int affected = orderMapper.update(null, new LambdaUpdateWrapper<TradeOrder>()
                .eq(TradeOrder::getId, id)
                .eq(TradeOrder::getBuyerId, buyerId)
                .eq(TradeOrder::getStatus, TradeOrderStatus.PENDING_PAYMENT.name())
                .set(TradeOrder::getStatus, TradeOrderStatus.CANCELLED.name())
                .set(TradeOrder::getCancelledAt, LocalDateTime.now()));
        if (affected == 0) {
            throw new BusinessException(ResultCode.CONFLICT, "仅待付款订单可以取消");
        }
        for (OrderItem item : items(id)) {
            productService.restoreStock(item.getProductId(), item.getQuantity());
        }
    }

    public void ship(Long id, Long sellerId, String trackingNo) {
        MerchantShop shop = productService.sellerShop(sellerId);
        TradeOrder order = require(id);
        if (!shop.getId().equals(order.getShopId())) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        int affected = orderMapper.update(null, new LambdaUpdateWrapper<TradeOrder>()
                .eq(TradeOrder::getId, id)
                .eq(TradeOrder::getShopId, shop.getId())
                .eq(TradeOrder::getStatus, TradeOrderStatus.PAID.name())
                .set(TradeOrder::getStatus, TradeOrderStatus.SHIPPED.name())
                .set(TradeOrder::getTrackingNo, trackingNo)
                .set(TradeOrder::getShippingTime, LocalDateTime.now()));
        if (affected == 0) {
            throw new BusinessException(ResultCode.CONFLICT, "仅待发货订单可以发货");
        }
        notificationService.send(order.getBuyerId(), "商家已发货",
                "订单 " + order.getOrderNo() + " 已发货，物流单号：" + trackingNo, "SHIP", id);
    }

    public void confirm(Long id, Long buyerId) {
        int affected = orderMapper.update(null, new LambdaUpdateWrapper<TradeOrder>()
                .eq(TradeOrder::getId, id)
                .eq(TradeOrder::getBuyerId, buyerId)
                .eq(TradeOrder::getStatus, TradeOrderStatus.SHIPPED.name())
                .set(TradeOrder::getStatus, TradeOrderStatus.COMPLETED.name())
                .set(TradeOrder::getCompletedAt, LocalDateTime.now()));
        if (affected == 0) {
            throw new BusinessException(ResultCode.CONFLICT, "仅待收货订单可以确认收货");
        }
        TradeOrder order = require(id);
        MerchantShop shop = shopMapper.selectById(order.getShopId());
        if (shop != null) {
            notificationService.send(shop.getSellerId(), "买家已确认收货",
                    "订单 " + order.getOrderNo() + " 已完成。", "ORDER", id);
        }
    }

    @Transactional
    public void review(Long orderId, Long buyerId, ReviewRequest request) {
        TradeOrder order = require(orderId);
        if (!buyerId.equals(order.getBuyerId())
                || !TradeOrderStatus.COMPLETED.name().equals(order.getStatus())) {
            throw new BusinessException(ResultCode.CONFLICT, "订单未完成，不能评价");
        }
        OrderItem item = itemMapper.selectById(request.getOrderItemId());
        if (item == null || !orderId.equals(item.getOrderId())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "订单商品不存在");
        }
        if (reviewMapper.selectCount(new LambdaQueryWrapper<ProductReview>()
                .eq(ProductReview::getOrderItemId, item.getId())) > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "该商品已经评价");
        }
        ProductReview review = new ProductReview();
        review.setOrderId(orderId);
        review.setOrderItemId(item.getId());
        review.setProductId(item.getProductId());
        review.setBuyerId(buyerId);
        review.setScore(request.getScore());
        review.setContent(request.getContent());
        reviewMapper.insert(review);
        MerchantShop shop = shopMapper.selectById(order.getShopId());
        if (shop != null) {
            notificationService.send(shop.getSellerId(), "收到商品评价",
                    item.getProductName() + " 获得 " + request.getScore() + " 星评价。", "REVIEW", orderId);
        }
    }

    public List<ReviewVO> productReviews(Long productId) {
        List<ProductReview> reviews = reviewMapper.selectList(new LambdaQueryWrapper<ProductReview>()
                .eq(ProductReview::getProductId, productId)
                .orderByDesc(ProductReview::getCreatedAt)
                .last("LIMIT 20"));
        Map<Long, UserEntity> users = userService.mapByIds(
                reviews.stream().map(ProductReview::getBuyerId).collect(Collectors.toList()));
        return reviews.stream().map(review -> {
            ReviewVO vo = new ReviewVO();
            vo.setId(review.getId());
            vo.setProductId(review.getProductId());
            UserEntity user = users.get(review.getBuyerId());
            vo.setBuyerName(user == null ? "匿名用户" : maskName(user.getRealName()));
            vo.setScore(review.getScore());
            vo.setContent(review.getContent());
            vo.setCreatedAt(review.getCreatedAt());
            return vo;
        }).collect(Collectors.toList());
    }

    public List<OrderVO> recent(int limit) {
        LoginUser admin = new LoginUser(null, null, UserRole.ADMIN.name(), null);
        return convertList(orderMapper.selectList(new LambdaQueryWrapper<TradeOrder>()
                .orderByDesc(TradeOrder::getCreatedAt)
                .last("LIMIT " + Math.max(1, limit))), admin);
    }

    public TradeOrder require(Long id) {
        TradeOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "订单不存在");
        }
        return order;
    }

    private List<OrderItem> items(Long orderId) {
        return itemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, orderId));
    }

    private List<OrderVO> convertList(List<TradeOrder> orders, LoginUser viewer) {
        if (orders.isEmpty()) return Collections.emptyList();
        List<Long> ids = orders.stream().map(TradeOrder::getId).collect(Collectors.toList());
        List<OrderItem> allItems = itemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .in(OrderItem::getOrderId, ids));
        Map<Long, List<OrderItem>> grouped = allItems.stream()
                .collect(Collectors.groupingBy(OrderItem::getOrderId));
        Map<Long, MerchantShop> shops = shopMapper.selectBatchIds(
                        orders.stream().map(TradeOrder::getShopId).distinct().collect(Collectors.toList()))
                .stream().collect(Collectors.toMap(MerchantShop::getId, Function.identity()));
        Map<Long, UserEntity> buyers = userService.mapByIds(
                orders.stream().map(TradeOrder::getBuyerId).collect(Collectors.toList()));
        Set<Long> reviewedItems = reviewMapper.selectList(new LambdaQueryWrapper<ProductReview>()
                        .in(ProductReview::getOrderId, ids))
                .stream().map(ProductReview::getOrderItemId).collect(Collectors.toSet());

        List<OrderVO> result = new ArrayList<>();
        for (TradeOrder order : orders) {
            OrderVO vo = new OrderVO();
            vo.setId(order.getId());
            vo.setOrderNo(order.getOrderNo());
            vo.setBuyerId(order.getBuyerId());
            UserEntity buyer = buyers.get(order.getBuyerId());
            vo.setBuyerName(buyer == null ? "-" : buyer.getRealName());
            vo.setShopId(order.getShopId());
            MerchantShop shop = shops.get(order.getShopId());
            vo.setShopName(shop == null ? "-" : shop.getName());
            vo.setTotalAmount(order.getTotalAmount());
            vo.setStatus(order.getStatus());
            vo.setStatusLabel(statusLabel(order.getStatus()));
            vo.setReceiverName(order.getReceiverName());
            vo.setReceiverPhone(order.getReceiverPhone());
            vo.setReceiverAddress(order.getReceiverAddress());
            vo.setRemark(order.getRemark());
            vo.setTrackingNo(order.getTrackingNo());
            vo.setCreatedAt(order.getCreatedAt());
            vo.setPaymentTime(order.getPaymentTime());
            vo.setShippingTime(order.getShippingTime());
            vo.setCompletedAt(order.getCompletedAt());
            List<OrderItemVO> itemVOs = new ArrayList<>();
            for (OrderItem item : grouped.getOrDefault(order.getId(), Collections.emptyList())) {
                OrderItemVO itemVO = new OrderItemVO();
                itemVO.setId(item.getId());
                itemVO.setProductId(item.getProductId());
                itemVO.setProductName(item.getProductName());
                itemVO.setProductImage(item.getProductImage());
                itemVO.setPrice(item.getPrice());
                itemVO.setQuantity(item.getQuantity());
                itemVO.setSubtotal(item.getSubtotal());
                itemVO.setReviewed(reviewedItems.contains(item.getId()));
                itemVOs.add(itemVO);
            }
            vo.setItems(itemVOs);
            boolean buyerOwner = viewer.getId() != null && viewer.getId().equals(order.getBuyerId());
            boolean sellerOwner = viewer.getId() != null && shop != null
                    && viewer.getId().equals(shop.getSellerId());
            vo.setCanPay(buyerOwner && "PENDING_PAYMENT".equals(order.getStatus()));
            vo.setCanCancel(buyerOwner && "PENDING_PAYMENT".equals(order.getStatus()));
            vo.setCanShip(sellerOwner && "PAID".equals(order.getStatus()));
            vo.setCanConfirm(buyerOwner && "SHIPPED".equals(order.getStatus()));
            vo.setCanReview(buyerOwner && "COMPLETED".equals(order.getStatus())
                    && itemVOs.stream().anyMatch(i -> !i.getReviewed()));
            result.add(vo);
        }
        return result;
    }

    private String maskName(String name) {
        if (!StringUtils.hasText(name)) return "匿名用户";
        return name.substring(0, 1) + "**";
    }

    private String statusLabel(String status) {
        try {
            return TradeOrderStatus.valueOf(status).getLabel();
        } catch (RuntimeException ex) {
            return status;
        }
    }
}
