package com.blockchain.wallet.repository;

import com.blockchain.wallet.model.Transaction;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository MongoDB — Transactions
 * Membre 1 - Backend Architect
 */
@Repository
public interface TransactionRepository extends MongoRepository<Transaction, String> {
    Optional<Transaction> findByTxHash(String txHash);
    List<Transaction> findByFromAddress(String fromAddress);
    List<Transaction> findByToAddress(String toAddress);
    List<Transaction> findByFromAddressOrToAddress(String from, String to);
    List<Transaction> findByStatus(Transaction.TransactionStatus status);
}
