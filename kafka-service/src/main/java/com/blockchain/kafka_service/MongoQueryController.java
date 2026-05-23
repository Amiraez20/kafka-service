package com.blockchain.kafka_service;

import com.blockchain.kafka_service.document.BalanceHistoryDocument;
import com.blockchain.kafka_service.document.TransactionDocument;
import com.blockchain.kafka_service.document.WalletDocument;
import com.blockchain.kafka_service.service.MongoEventPersistenceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class MongoQueryController {

    private final MongoEventPersistenceService persistenceService;

    public MongoQueryController(MongoEventPersistenceService persistenceService) {
        this.persistenceService = persistenceService;
    }

    @GetMapping("/wallets")
    public ResponseEntity<List<WalletDocument>> getAllWallets() {
        return ResponseEntity.ok(persistenceService.getAllWallets());
    }

    @GetMapping("/wallets/{address}")
    public ResponseEntity<WalletDocument> getWallet(@PathVariable String address) {
        Optional<WalletDocument> wallet = persistenceService.getWalletByAddress(address);
        return wallet.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/transactions/{address}")
    public ResponseEntity<List<TransactionDocument>> getTransactions(@PathVariable String address) {
        return ResponseEntity.ok(persistenceService.getTransactionsByFromAddress(address));
    }

    @GetMapping("/balance/{address}/latest")
    public ResponseEntity<BalanceHistoryDocument> getLatestBalance(@PathVariable String address) {
        Optional<BalanceHistoryDocument> latest = persistenceService.getLatestBalance(address);
        return latest.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/balance/{address}/history")
    public ResponseEntity<List<BalanceHistoryDocument>> getBalanceHistory(@PathVariable String address) {
        return ResponseEntity.ok(persistenceService.getBalanceHistory(address));
    }
}
