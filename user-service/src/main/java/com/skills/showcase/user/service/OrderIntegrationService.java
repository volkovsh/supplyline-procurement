package com.skills.showcase.user.service;

import com.skills.showcase.user.client.OrderFeignClient;
import com.skills.showcase.user.dto.OrderSummaryDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@RequiredArgsConstructor
public class OrderIntegrationService {

    private final WebClient orderWebClient;
    private final RestTemplate orderRestTemplate;
    private final OrderFeignClient orderFeignClient;

    public OrderSummaryDto fetchViaWebClient(Long orderId) {
        return orderWebClient
                .get()
                .uri("/api/requisitions/{id}", orderId)
                .retrieve()
                .bodyToMono(OrderSummaryDto.class)
                .block();
    }

    public OrderSummaryDto fetchViaRestTemplate(Long orderId) {
        return orderRestTemplate.getForObject("/api/requisitions/{id}", OrderSummaryDto.class, orderId);
    }

    public OrderSummaryDto fetchViaFeign(Long orderId) {
        return orderFeignClient.getRequisition(orderId);
    }
}
