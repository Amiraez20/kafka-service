package com.blockchain.blockchain_service.dto;

public class BalanceResponse {
    private String address;
    private double balance;
    private String currency;
    private String network;

    public BalanceResponse() {}
    public BalanceResponse(String address, double balance, String currency, String network) {
        this.address  = address;
        this.balance  = balance;
        this.currency = currency;
        this.network  = network;
    }

    public String getAddress()           { return address; }
    public void   setAddress(String v)   { this.address = v; }
    public double getBalance()           { return balance; }
    public void   setBalance(double v)   { this.balance = v; }
    public String getCurrency()          { return currency; }
    public void   setCurrency(String v)  { this.currency = v; }
    public String getNetwork()           { return network; }
    public void   setNetwork(String v)   { this.network = v; }
}
