package com.blockchain.wallet.repository;

import com.blockchain.wallet.model.Wallet;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository MongoDB — Wallets
 * Membre 1 - Backend Architect
 * (Membre 4 ajoutera les index et optimisations MongoDB)
 */
@Repository
public interface WalletRepository extends MongoRepository<Wallet, String> {
    Optional<Wallet> findByAddress(String address);
    List<Wallet> findByUserId(String userId);
    List<Wallet> findByUserIdAndActiveTrue(String userId);
    boolean existsByAddress(String address);
}
