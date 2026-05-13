package com.blockchain.kafka_service;

public class WalletCreatedEvent {

    private String address;
    private String label;

    public WalletCreatedEvent() {}

    public WalletCreatedEvent(String address, String label) {
        this.address = address;
        this.label = label;
    }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    @Override
    public String toString() {
        return "WalletCreatedEvent{address=" + address + ", label=" + label + "}";
    }
}