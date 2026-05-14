package com.blockchain.blockchain_service.dto;

public class SendTransactionRequest {
    private String fromAddress;
    private String toAddress;
    private double amount;

    public SendTransactionRequest() {}

    public String getFromAddress()          { return fromAddress; }
    public void   setFromAddress(String v)  { this.fromAddress = v; }
    public String getToAddress()            { return toAddress; }
    public void   setToAddress(String v)    { this.toAddress = v; }
    public double getAmount()               { return amount; }
    public void   setAmount(double v)       { this.amount = v; }
}
