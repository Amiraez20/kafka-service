package com.blockchain.blockchain_service.events;

/**
 * Copie exacte de BalanceCheckedEvent du Membre 3 (kafka-service).
 * Doit rester synchronisée avec :
 *   com.blockchain.kafka_service.BalanceCheckedEvent
 *
 * Topic Kafka : "balance-checked"
 */
public class BalanceCheckedEvent {

    private String address;
    private double balance;

    public BalanceCheckedEvent() {}

    public BalanceCheckedEvent(String address, double balance) {
        this.address = address;
        this.balance = balance;
    }

    public String getAddress()           { return address; }
    public void   setAddress(String v)   { this.address = v; }
    public double getBalance()           { return balance; }
    public void   setBalance(double v)   { this.balance = v; }

    @Override
    public String toString() {
        return "BalanceCheckedEvent{address=" + address + ", balance=" + balance + "}";
    }
}
