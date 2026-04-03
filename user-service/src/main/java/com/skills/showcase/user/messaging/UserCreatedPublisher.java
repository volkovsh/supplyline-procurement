package com.skills.showcase.user.messaging;

import com.skills.showcase.user.dto.UserResponseDto;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserCreatedPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${supplyline.rabbit.exchange}")
    private String exchange;

    @Value("${supplyline.rabbit.routing-key}")
    private String routingKey;

    public void publish(UserResponseDto user) {
        Map<String, Object> payload =
                Map.of("memberId", user.getId(), "email", user.getEmail(), "role", user.getRole());
        rabbitTemplate.convertAndSend(exchange, routingKey, payload);
        log.info("Published member.registered memberId={}", user.getId());
    }
}
