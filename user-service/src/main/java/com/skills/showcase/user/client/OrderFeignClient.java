package com.skills.showcase.user.client;

import com.skills.showcase.user.dto.OrderSummaryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "order-service", url = "${supplyline.requisitions.base-url}")
public interface OrderFeignClient {

    @GetMapping("/api/requisitions/{id}")
    OrderSummaryDto getRequisition(@PathVariable("id") Long id);
}
