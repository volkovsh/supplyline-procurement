package com.skills.showcase.order.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.skills.showcase.order.domain.ShopOrder;
import com.skills.showcase.order.dto.CreateOrderRequest;
import com.skills.showcase.order.dto.OrderResponse;
import com.skills.showcase.order.kafka.OrderEventPublisher;
import com.skills.showcase.order.repo.OrderRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderEventPublisher orderEventPublisher;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(orderRepository, orderEventPublisher, new ObjectMapper());
        ReflectionTestUtils.setField(orderService, "requisitionsTopic", "supplyline.requisitions");
    }

    @Test
    void create_persistsAndSendsKafka() {
        CreateOrderRequest req = new CreateOrderRequest();
        req.setProductCode("SKU-1");
        req.setQuantity(2);
        req.setTotalAmount(new BigDecimal("19.99"));

        when(orderRepository.save(any(ShopOrder.class)))
                .thenAnswer(inv -> {
                    ShopOrder o = inv.getArgument(0);
                    o.setId(99L);
                    return o;
                });

        OrderResponse response = orderService.create(req);

        assertThat(response.getId()).isEqualTo(99L);
        assertThat(response.getStatus()).isEqualTo("NEW");
        verify(orderRepository).save(any(ShopOrder.class));
        verify(orderEventPublisher).publish(eq("supplyline.requisitions"), eq("99"), any(String.class));
    }
}
