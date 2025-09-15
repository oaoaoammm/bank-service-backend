package com.olontsev.services;

import com.olontsev.entities.AccountEvent;
import com.olontsev.repositories.AccountEventRepository;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class AccountEventConsumer {
    private final AccountEventRepository _accountEventRepository;

    public AccountEventConsumer(AccountEventRepository accountEventRepository) {
        _accountEventRepository = accountEventRepository;
    }

    @KafkaListener(topics = "account-topic", groupId = "storage-group")
    public void consumeAccountEvent(ConsumerRecord<String, String> record) {
        AccountEvent event = new AccountEvent();
        event.setAccountId(record.key());
        event.setJsonEvents(record.value());
        _accountEventRepository.save(event);
    }
}
