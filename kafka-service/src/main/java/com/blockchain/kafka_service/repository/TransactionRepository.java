package com.blockchain.kafka_service.repository;

import com.blockchain.kafka_service.document.TransactionDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransactionRepository extends MongoRepository<TransactionDocument, String> {
    List<TransactionDocument> findByFromAddress(String fromAddress);
    List<TransactionDocument> findByToAddress(String toAddress);
    List<TransactionDocument> findByStatus(String status);
}
