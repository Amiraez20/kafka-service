package com.blockchain.blockchain_service.events;

/**
 * Copie exacte de TransactionEvent du Membre 3 (kafka-service).
 * Doit rester synchronisée avec :
 *   com.blockchain.kafka_service.TransactionEvent
 *
 * Topics Kafka : "transaction-initiated"
 */
public class TransactionEvent {

    private String fromAddress;
    private String toAddress;
    private double amount;
    private String status;

    public TransactionEvent() {}

    public TransactionEvent(String fromAddress, String toAddress, double amount, String status) {
        this.fromAddress = fromAddress;
        this.toAddress   = toAddress;
        this.amount      = amount;
        this.status      = status;
    }

    public String getFromAddress()              { return fromAddress; }
    public void   setFromAddress(String v)      { this.fromAddress = v; }
    public String getToAddress()                { return toAddress; }
    public void   setToAddress(String v)        { this.toAddress = v; }
    public double getAmount()                   { return amount; }
    public void   setAmount(double v)           { this.amount = v; }
    public String getStatus()                   { return status; }
    public void   setStatus(String v)           { this.status = v; }

    @Override
    public String toString() {
        return "TransactionEvent{from=" + fromAddress + ", to=" + toAddress
                + ", amount=" + amount + ", status=" + status + "}";
    }
}
