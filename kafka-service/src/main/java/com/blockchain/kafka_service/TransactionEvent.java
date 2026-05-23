package com.blockchain.kafka_service;

public class TransactionEvent {

    private String fromAddress;
    private String toAddress;
    private double amount;
    private String status;

    public TransactionEvent() {}

    public TransactionEvent(String fromAddress, String toAddress, double amount, String status) {
        this.fromAddress = fromAddress;
        this.toAddress = toAddress;
        this.amount = amount;
        this.status = status;
    }

    public String getFromAddress() { return fromAddress; }
    public void setFromAddress(String fromAddress) { this.fromAddress = fromAddress; }

    public String getToAddress() { return toAddress; }
    public void setToAddress(String toAddress) { this.toAddress = toAddress; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "TransactionEvent{from=" + fromAddress + ", to=" + toAddress + ", amount=" + amount + ", status=" + status + "}";
    }
}
