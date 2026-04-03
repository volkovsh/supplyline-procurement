package com.skills.showcase.order.dto;

import java.math.BigDecimal;
import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class OrderResponse {
    Long id;
    String productCode;
    Integer quantity;
    BigDecimal totalAmount;
    String status;
    Instant createdAt;
}
