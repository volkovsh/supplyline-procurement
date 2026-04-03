package com.skills.showcase.order.kafka;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class OrderEventsListener {

    @KafkaListener(topics = "${supplyline.kafka.topic}")
    public void onRequisitionEvent(String payload) {
        log.info("Kafka consumer received requisition event: {}", payload);
    }
}
