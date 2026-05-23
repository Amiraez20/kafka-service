package com.blockchain.kafka_service.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document(collection = "balance_history")
public class BalanceHistoryDocument {

    @Id
    private String id;

    @Indexed
    private String address;

    private double balance;
    private LocalDateTime checkedAt;

    public BalanceHistoryDocument() {}

    public BalanceHistoryDocument(String address, double balance) {
        this.address = address;
        this.balance = balance;
        this.checkedAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }
    public LocalDateTime getCheckedAt() { return checkedAt; }
    public void setCheckedAt(LocalDateTime checkedAt) { this.checkedAt = checkedAt; }
}
