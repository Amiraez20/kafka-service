package com.blockchain.kafka_service;

public class BalanceCheckedEvent {

    private String address;
    private double balance;

    public BalanceCheckedEvent() {}

    public BalanceCheckedEvent(String address, double balance) {
        this.address = address;
        this.balance = balance;
    }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }

    @Override
    public String toString() {
        return "BalanceCheckedEvent{address=" + address + ", balance=" + balance + "}";
    }
}
