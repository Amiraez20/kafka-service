package com.blockchain.kafka_service.repository;

import com.blockchain.kafka_service.document.BalanceHistoryDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BalanceHistoryRepository extends MongoRepository<BalanceHistoryDocument, String> {
    List<BalanceHistoryDocument> findByAddressOrderByCheckedAtDesc(String address);
    Optional<BalanceHistoryDocument> findFirstByAddressOrderByCheckedAtDesc(String address);
}
