package com.skills.showcase.order.web;

import com.skills.showcase.order.dto.CreateOrderRequest;
import com.skills.showcase.order.dto.OrderResponse;
import com.skills.showcase.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/requisitions")
@RequiredArgsConstructor
@Tag(name = "Заявки на снабжение", description = "Создание и просмотр заявок, статистика по статусам")
public class RequisitionController {

    private final OrderService orderService;

    @GetMapping("/{id}")
    @Operation(summary = "Заявка по идентификатору")
    public ResponseEntity<OrderResponse> byId(@PathVariable Long id) {
        return orderService.findById(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Создать заявку (SKU, количество, сумма)")
    public OrderResponse create(@Valid @RequestBody CreateOrderRequest request) {
        return orderService.create(request);
    }

    @GetMapping("/stats/by-status")
    @Operation(summary = "Количество заявок по статусам")
    public Map<String, Long> stats() {
        return orderService.countByStatus();
    }
}
