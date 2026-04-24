package com.example.tokensystem.event;

import org.springframework.stereotype.Component;

@Component
public class EventPublisher {
    public void publish(String eventType, Object payload) {
        System.out.println("EVENT -> " + eventType + " : " + payload);
    }
}