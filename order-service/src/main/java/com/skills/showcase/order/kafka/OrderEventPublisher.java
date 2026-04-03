package com.skills.showcase.order.kafka;

public interface OrderEventPublisher {

    void publish(String topic, String key, String payload);
}
