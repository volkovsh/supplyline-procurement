package com.skills.showcase.order.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class CreateOrderRequest {

    @NotBlank
    private String productCode;

    @NotNull
    @Min(1)
    private Integer quantity;

    @NotNull
    private BigDecimal totalAmount;
}
