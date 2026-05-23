package com.blockchain.wallet.kafka;

import com.blockchain.wallet.model.Transaction;
import com.blockchain.wallet.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Kafka Consumer — Reçoit les réponses des autres membres
 *
 * Écoute :
 *   - transaction-events : reçoit les confirmations de Membre 2 (tx broadcastée/confirmée)
 *
 * Membre 1 - Backend Architect
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaConsumerService {

    private final TransactionRepository transactionRepository;

    /**
     * Écoute les mises à jour de transactions publiées par Membre 2
     * Ex: tx broadcastée sur BTC, confirmations reçues, etc.
     */
    @KafkaListener(topics = "${kafka.topic.transaction}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeTransactionEvent(Map<String, Object> event) {
        String eventType = (String) event.get("eventType");
        log.info("Kafka ◀ Reçu événement : {}", eventType);

        switch (eventType != null ? eventType : "") {

            case "TRANSACTION_BROADCAST":
                // Membre 2 a broadcasté la tx sur BTC TestNet
                handleTransactionBroadcast(event);
                break;

            case "TRANSACTION_CONFIRMED":
                // Membre 2 a reçu une confirmation de la blockchain
                handleTransactionConfirmed(event);
                break;

            case "TRANSACTION_FAILED":
                // Membre 2 signale un échec
                handleTransactionFailed(event);
                break;

            default:
                // Ignorer les événements qu'on a nous-mêmes publiés (TRANSACTION_INITIATED)
                if (!"TRANSACTION_INITIATED".equals(eventType)) {
                    log.warn("Événement inconnu reçu : {}", eventType);
                }
        }
    }

    private void handleTransactionBroadcast(Map<String, Object> event) {
        String transactionId = (String) event.get("transactionId");
        String txHash = (String) event.get("txHash");

        transactionRepository.findById(transactionId).ifPresent(tx -> {
            tx.setTxHash(txHash);
            tx.setStatus(Transaction.TransactionStatus.BROADCAST);
            transactionRepository.save(tx);
            log.info("Transaction {} broadcastée sur BTC avec hash : {}", transactionId, txHash);
        });
    }

    private void handleTransactionConfirmed(Map<String, Object> event) {
        String txHash = (String) event.get("txHash");
        Integer confirmations = event.containsKey("confirmations")
                ? ((Number) event.get("confirmations")).intValue() : 1;
        Long blockHeight = event.containsKey("blockHeight")
                ? ((Number) event.get("blockHeight")).longValue() : null;

        transactionRepository.findByTxHash(txHash).ifPresent(tx -> {
            tx.setConfirmations(confirmations);
            tx.setBlockHeight(blockHeight);
            tx.setStatus(confirmations >= 6
                    ? Transaction.TransactionStatus.COMPLETED
                    : Transaction.TransactionStatus.CONFIRMED);
            if (confirmations >= 1 && tx.getConfirmedAt() == null) {
                tx.setConfirmedAt(LocalDateTime.now());
            }
            transactionRepository.save(tx);
            log.info("Transaction {} confirmée ({} confirmations)", txHash, confirmations);
        });
    }

    private void handleTransactionFailed(Map<String, Object> event) {
        String transactionId = (String) event.get("transactionId");

        transactionRepository.findById(transactionId).ifPresent(tx -> {
            tx.setStatus(Transaction.TransactionStatus.FAILED);
            transactionRepository.save(tx);
            log.error("Transaction {} a échoué", transactionId);
        });
    }
}
