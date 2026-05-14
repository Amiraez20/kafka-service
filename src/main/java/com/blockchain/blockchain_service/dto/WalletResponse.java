package com.blockchain.blockchain_service.dto;

public class WalletResponse {
    private String address;
    private String label;
    private String network;

    public WalletResponse() {}
    public WalletResponse(String address, String label, String network) {
        this.address = address;
        this.label   = label;
        this.network = network;
    }

    public String getAddress()          { return address; }
    public void   setAddress(String v)  { this.address = v; }
    public String getLabel()            { return label; }
    public void   setLabel(String v)    { this.label = v; }
    public String getNetwork()          { return network; }
    public void   setNetwork(String v)  { this.network = v; }
}
