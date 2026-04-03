package com.skills.showcase.user.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class OrderSummaryDto {
    private Long id;
    private String productCode;
    private Integer quantity;
    private BigDecimal totalAmount;
    private String status;
}
