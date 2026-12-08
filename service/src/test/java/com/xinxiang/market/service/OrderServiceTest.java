package com.xinxiang.market.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.xinxiang.market.common.api.ResultCode;
import com.xinxiang.market.common.exception.BusinessException;
import com.xinxiang.market.domain.entity.TradeOrder;
import com.xinxiang.market.domain.enums.TradeOrderStatus;
import com.xinxiang.market.domain.vo.ReviewVO;
import com.xinxiang.market.mapper.MerchantShopMapper;
import com.xinxiang.market.mapper.OrderItemMapper;
import com.xinxiang.market.mapper.PaymentRecordMapper;
import com.xinxiang.market.mapper.ProductReviewMapper;
import com.xinxiang.market.mapper.TradeOrderMapper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    @Mock private TradeOrderMapper orderMapper;
    @Mock private OrderItemMapper itemMapper;
    @Mock private PaymentRecordMapper paymentMapper;
    @Mock private ProductReviewMapper reviewMapper;
    @Mock private MerchantShopMapper shopMapper;
    @Mock private ProductService productService;
    @Mock private CartService cartService;
    @Mock private AddressService addressService;
    @Mock private UserService userService;
    @Mock private NotificationService notificationService;
    @InjectMocks private OrderService service;

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, TradeOrder.class);
        TableInfoHelper.initTableInfo(assistant,
                com.xinxiang.market.domain.entity.ProductReview.class);
    }

    @Test
    void buyerCannotPayAnotherUsersOrder() {
        when(orderMapper.selectById(1L)).thenReturn(order(1L, 4L,
                TradeOrderStatus.PENDING_PAYMENT.name()));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> service.pay(1L, 99L));

        assertEquals(ResultCode.FORBIDDEN, exception.getCode());
    }

    @Test
    void paymentFailsWhenOrderStateChanged() {
        when(orderMapper.selectById(1L)).thenReturn(order(1L, 4L,
                TradeOrderStatus.PENDING_PAYMENT.name()));
        when(orderMapper.update(any(), any(Wrapper.class))).thenReturn(0);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> service.pay(1L, 4L));

        assertEquals(ResultCode.CONFLICT, exception.getCode());
    }

    @Test
    void cannotConfirmBeforeShipment() {
        when(orderMapper.update(any(), any(Wrapper.class))).thenReturn(0);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> service.confirm(1L, 4L));

        assertEquals(ResultCode.CONFLICT, exception.getCode());
    }

    private TradeOrder order(Long id, Long buyerId, String status) {
        TradeOrder order = new TradeOrder();
        order.setId(id);
        order.setBuyerId(buyerId);
        order.setShopId(1L);
        order.setStatus(status);
        order.setTotalAmount(new BigDecimal("99.80"));
        return order;
    }
}
