package com.blockchain.wallet.kafka;

import com.blockchain.wallet.model.Transaction;
import com.blockchain.wallet.model.Wallet;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Kafka Producer — Publie les événements vers les autres membres
 *
 * Topics publiés :
 *   - wallet-events      → Membre 3 (Kafka Engineer) / Membre 4 (Data)
 *   - transaction-events → Membre 2 (Blockchain Dev) pour broadcaster sur BTC
 *   - balance-events     → Membre 5 (Frontend) pour mise à jour en temps réel
 *
 * Membre 1 - Backend Architect
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaProducerService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${kafka.topic.transaction}")
    private String transactionTopic;

    @Value("${kafka.topic.wallet}")
    private String walletTopic;

    @Value("${kafka.topic.balance}")
    private String balanceTopic;

    /** Événement : nouveau wallet créé */
    public void publishWalletCreated(Wallet wallet) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "WALLET_CREATED");
        event.put("address", wallet.getAddress());
        event.put("userId", wallet.getUserId());
        event.put("label", wallet.getLabel());
        event.put("network", wallet.getNetwork());
        event.put("timestamp", LocalDateTime.now().toString());

        kafkaTemplate.send(walletTopic, wallet.getAddress(), event);
        log.info("Kafka ▶ WALLET_CREATED : {}", wallet.getAddress());
    }

    /**
     * Événement : transaction initiée
     * Membre 2 consomme ce topic pour broadcaster la tx sur BTC TestNet
     */
    public void publishTransactionInitiated(Transaction tx, String privateKeyWIF) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "TRANSACTION_INITIATED");
        event.put("transactionId", tx.getId());
        event.put("fromAddress", tx.getFromAddress());
        event.put("toAddress", tx.getToAddress());
        event.put("amountSatoshis", tx.getAmountSatoshis());
        event.put("feeSatoshis", tx.getFeeSatoshis());
        event.put("privateKeyWIF", privateKeyWIF);
        event.put("network", tx.getNetwork());
        event.put("memo", tx.getMemo());
        event.put("timestamp", LocalDateTime.now().toString());

        kafkaTemplate.send(transactionTopic, tx.getId(), event);
        log.info("Kafka ▶ TRANSACTION_INITIATED : {} sats de {} vers {}",
                tx.getAmountSatoshis(), tx.getFromAddress(), tx.getToAddress());
    }

    /** Événement : balance d'une adresse mise à jour */
    public void publishBalanceUpdated(String address, Long balanceSatoshis) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "BALANCE_UPDATED");
        event.put("address", address);
        event.put("balanceSatoshis", balanceSatoshis);
        event.put("balanceBTC", balanceSatoshis / 100_000_000.0);
        event.put("timestamp", LocalDateTime.now().toString());

        kafkaTemplate.send(balanceTopic, address, event);
        log.info("Kafka ▶ BALANCE_UPDATED : {} = {} sats", address, balanceSatoshis);
    }
}
