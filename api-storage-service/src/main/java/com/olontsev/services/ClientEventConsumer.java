package com.olontsev.services;

import com.olontsev.entities.ClientEvent;
import com.olontsev.repositories.ClientEventRepository;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class ClientEventConsumer {
    private final ClientEventRepository _clientEventRepository;

    public ClientEventConsumer(ClientEventRepository clientEventRepository) {
        _clientEventRepository = clientEventRepository;
    }

    @KafkaListener(topics = "client-topic", groupId = "storage-group")
    public void consumeClientEvent(ConsumerRecord<String, String> record) {
        ClientEvent event = new ClientEvent();
        event.setClientId(record.key());
        event.setJsonEvents(record.value());
        _clientEventRepository.save(event);
    }
}
