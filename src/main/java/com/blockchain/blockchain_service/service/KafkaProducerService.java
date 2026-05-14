package com.blockchain.blockchain_service.service;

import com.blockchain.blockchain_service.events.BalanceCheckedEvent;
import com.blockchain.blockchain_service.events.TransactionEvent;
import com.blockchain.blockchain_service.events.WalletCreatedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * Producteur Kafka du Membre 2.
 *
 * Publie exactement sur les mêmes topics que ceux écoutés par le Membre 3 :
 *   - "wallet-created"
 *   - "transaction-initiated"
 *   - "balance-checked"
 *
 * Le Membre 3 (TransactionConsumer) va les recevoir automatiquement.
 */
@Service
public class KafkaProducerService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public KafkaProducerService(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishWalletCreated(String address, String label) {
        WalletCreatedEvent event = new WalletCreatedEvent(address, label);
        System.out.println("[KAFKA → Membre 3] wallet-created : " + event);
        kafkaTemplate.send("wallet-created", event);
    }

    public void publishTransaction(String from, String to, double amount, String status) {
        TransactionEvent event = new TransactionEvent(from, to, amount, status);
        System.out.println("[KAFKA → Membre 3] transaction-initiated : " + event);
        kafkaTemplate.send("transaction-initiated", event);
    }

    public void publishBalanceChecked(String address, double balance) {
        BalanceCheckedEvent event = new BalanceCheckedEvent(address, balance);
        System.out.println("[KAFKA → Membre 3] balance-checked : " + event);
        kafkaTemplate.send("balance-checked", event);
    }
}
