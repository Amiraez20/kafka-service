package com.blockchain.kafka_service.repository;

import com.blockchain.kafka_service.document.WalletDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface WalletRepository extends MongoRepository<WalletDocument, String> {
    Optional<WalletDocument> findByAddress(String address);
    boolean existsByAddress(String address);
}
