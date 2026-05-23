package com.blockchain.kafka_service;

import com.blockchain.kafka_service.service.MongoEventPersistenceService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class TransactionConsumer {

    private final ObjectMapper mapper = new ObjectMapper();
    private final MongoEventPersistenceService persistenceService;

    public TransactionConsumer(MongoEventPersistenceService persistenceService) {
        this.persistenceService = persistenceService;
    }

    @KafkaListener(topics = "transaction-initiated", groupId = "kafka-group")
    public void receiveTransaction(String message) {
        try {
            TransactionEvent event = mapper.readValue(message, TransactionEvent.class);
            System.out.println("=== TRANSACTION REÇUE ===");
            System.out.println("  De     : " + event.getFromAddress());
            System.out.println("  Vers   : " + event.getToAddress());
            System.out.println("  Montant: " + event.getAmount() + " BTC");
            System.out.println("  Status : " + event.getStatus());

            persistenceService.saveTransaction(
                    event.getFromAddress(),
                    event.getToAddress(),
                    event.getAmount(),
                    event.getStatus()
            );
        } catch (Exception e) {
            System.out.println("Erreur lecture transaction : " + e.getMessage());
        }
    }

    @KafkaListener(topics = "wallet-created", groupId = "kafka-group")
    public void receiveWalletCreated(String message) {
        try {
            WalletCreatedEvent event = mapper.readValue(message, WalletCreatedEvent.class);
            System.out.println("=== WALLET CRÉÉ ===");
            System.out.println("  Adresse: " + event.getAddress());
            System.out.println("  Label  : " + event.getLabel());

            persistenceService.saveWallet(event.getAddress(), event.getLabel());
        } catch (Exception e) {
            System.out.println("Erreur lecture wallet : " + e.getMessage());
        }
    }

    @KafkaListener(topics = "balance-checked", groupId = "kafka-group")
    public void receiveBalanceChecked(String message) {
        try {
            BalanceCheckedEvent event = mapper.readValue(message, BalanceCheckedEvent.class);
            System.out.println("=== BALANCE CONSULTÉE ===");
            System.out.println("  Adresse: " + event.getAddress());
            System.out.println("  Balance: " + event.getBalance() + " BTC");

            persistenceService.saveBalanceCheck(event.getAddress(), event.getBalance());
        } catch (Exception e) {
            System.out.println("Erreur lecture balance : " + e.getMessage());
        }
    }
}
