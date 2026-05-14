package com.blockchain.blockchain_service.events;

/**
 * Copie exacte de WalletCreatedEvent du Membre 3 (kafka-service).
 * Doit rester synchronisée avec :
 *   com.blockchain.kafka_service.WalletCreatedEvent
 *
 * Topic Kafka : "wallet-created"
 */
public class WalletCreatedEvent {

    private String address;
    private String label;

    public WalletCreatedEvent() {}

    public WalletCreatedEvent(String address, String label) {
        this.address = address;
        this.label   = label;
    }

    public String getAddress()          { return address; }
    public void   setAddress(String v)  { this.address = v; }
    public String getLabel()            { return label; }
    public void   setLabel(String v)    { this.label = v; }

    @Override
    public String toString() {
        return "WalletCreatedEvent{address=" + address + ", label=" + label + "}";
    }
}
