package com.olontsev.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class EventProducer {
    private final KafkaTemplate<String, String> _kafkaTemplate;
    private final ObjectMapper _objectMapper;


    public EventProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        _kafkaTemplate = kafkaTemplate;
        _objectMapper = objectMapper;
    }

    public void sendClientEvent(String clientId, Object eventData) {
        try {
            String json = _objectMapper.writeValueAsString(eventData);
            _kafkaTemplate.send("client-topic", clientId, json);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public void sendAccountEvent(String accountId, Object eventData) {
        try {
            String json = _objectMapper.writeValueAsString(eventData);
            _kafkaTemplate.send("account-topic", accountId, json);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
