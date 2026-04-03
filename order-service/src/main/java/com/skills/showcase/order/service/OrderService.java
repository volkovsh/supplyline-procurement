package com.skills.showcase.order.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skills.showcase.order.domain.ShopOrder;
import com.skills.showcase.order.dto.CreateOrderRequest;
import com.skills.showcase.order.dto.OrderResponse;
import com.skills.showcase.order.kafka.OrderEventPublisher;
import com.skills.showcase.order.repo.OrderRepository;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderEventPublisher orderEventPublisher;
    private final ObjectMapper objectMapper;

    @Value("${supplyline.kafka.topic}")
    private String requisitionsTopic;

    @Transactional
    public OrderResponse create(CreateOrderRequest request) {
        ShopOrder entity = ShopOrder.builder()
                .productCode(request.getProductCode())
                .quantity(request.getQuantity())
                .totalAmount(request.getTotalAmount())
                .status("NEW")
                .createdAt(Instant.now())
                .build();
        ShopOrder saved = orderRepository.save(entity);
        publishEvent(saved);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Optional<OrderResponse> findById(Long id) {
        return orderRepository.findById(id).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countByStatus() {
        List<ShopOrder> all = orderRepository.findAll();
        Map<String, Long> map = new HashMap<>();
        all.stream()
                .map(ShopOrder::getStatus)
                .forEach(s -> map.merge(s, 1L, Long::sum));
        return map;
    }

    private void publishEvent(ShopOrder order) {
        try {
            Map<String, Object> payload = Map.of(
                    "requisitionId", order.getId(),
                    "sku", order.getProductCode(),
                    "quantity", order.getQuantity(),
                    "status", order.getStatus());
            String json = objectMapper.writeValueAsString(payload);
            orderEventPublisher.publish(requisitionsTopic, String.valueOf(order.getId()), json);
            log.info("Published requisition event requisitionId={}", order.getId());
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Kafka payload serialization failed", e);
        }
    }

    private OrderResponse toResponse(ShopOrder o) {
        return OrderResponse.builder()
                .id(o.getId())
                .productCode(o.getProductCode())
                .quantity(o.getQuantity())
                .totalAmount(o.getTotalAmount())
                .status(o.getStatus())
                .createdAt(o.getCreatedAt())
                .build();
    }
}
