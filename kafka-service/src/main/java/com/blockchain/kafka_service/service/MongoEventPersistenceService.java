package com.blockchain.kafka_service.service;

import com.blockchain.kafka_service.document.BalanceHistoryDocument;
import com.blockchain.kafka_service.document.TransactionDocument;
import com.blockchain.kafka_service.document.WalletDocument;
import com.blockchain.kafka_service.repository.BalanceHistoryRepository;
import com.blockchain.kafka_service.repository.TransactionRepository;
import com.blockchain.kafka_service.repository.WalletRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MongoEventPersistenceService {

    private final TransactionRepository transactionRepository;
    private final WalletRepository walletRepository;
    private final BalanceHistoryRepository balanceHistoryRepository;

    public MongoEventPersistenceService(
            TransactionRepository transactionRepository,
            WalletRepository walletRepository,
            BalanceHistoryRepository balanceHistoryRepository
    ) {
        this.transactionRepository = transactionRepository;
        this.walletRepository = walletRepository;
        this.balanceHistoryRepository = balanceHistoryRepository;
    }

    public TransactionDocument saveTransaction(String fromAddress, String toAddress, double amount, String status) {
        TransactionDocument doc = new TransactionDocument(fromAddress, toAddress, amount, status);
        TransactionDocument saved = transactionRepository.save(doc);
        System.out.println("[MONGO] Transaction sauvegardée id=" + saved.getId());
        return saved;
    }

    public List<TransactionDocument> getTransactionsByFromAddress(String address) {
        return transactionRepository.findByFromAddress(address);
    }

    public WalletDocument saveWallet(String address, String label) {
        Optional<WalletDocument> existing = walletRepository.findByAddress(address);
        if (existing.isPresent()) {
            System.out.println("[MONGO] Wallet déjà existant : " + address);
            return existing.get();
        }
        WalletDocument doc = new WalletDocument(address, label);
        WalletDocument saved = walletRepository.save(doc);
        System.out.println("[MONGO] Wallet sauvegardé id=" + saved.getId());
        return saved;
    }

    public Optional<WalletDocument> getWalletByAddress(String address) {
        return walletRepository.findByAddress(address);
    }

    public List<WalletDocument> getAllWallets() {
        return walletRepository.findAll();
    }

    public BalanceHistoryDocument saveBalanceCheck(String address, double balance) {
        BalanceHistoryDocument doc = new BalanceHistoryDocument(address, balance);
        BalanceHistoryDocument saved = balanceHistoryRepository.save(doc);
        System.out.println("[MONGO] Balance sauvegardée : " + address + " = " + balance + " BTC");
        return saved;
    }

    public List<BalanceHistoryDocument> getBalanceHistory(String address) {
        return balanceHistoryRepository.findByAddressOrderByCheckedAtDesc(address);
    }

    public Optional<BalanceHistoryDocument> getLatestBalance(String address) {
        return balanceHistoryRepository.findFirstByAddressOrderByCheckedAtDesc(address);
    }
}
