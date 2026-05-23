package com.blockchain.kafka_service;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class TransactionProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public TransactionProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendTransaction(TransactionEvent event) {
        System.out.println("[KAFKA SEND] transaction-initiated : " + event);
        kafkaTemplate.send("transaction-initiated", event);
    }

    public void sendWalletCreated(WalletCreatedEvent event) {
        System.out.println("[KAFKA SEND] wallet-created : " + event);
        kafkaTemplate.send("wallet-created", event);
    }

    public void sendBalanceChecked(BalanceCheckedEvent event) {
        System.out.println("[KAFKA SEND] balance-checked : " + event);
        kafkaTemplate.send("balance-checked", event);
    }
}
