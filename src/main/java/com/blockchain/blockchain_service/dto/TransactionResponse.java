package com.blockchain.blockchain_service.dto;

public class TransactionResponse {
    private String txId;
    private String fromAddress;
    private String toAddress;
    private double amount;
    private String status;

    public TransactionResponse() {}
    public TransactionResponse(String txId, String fromAddress,
                                String toAddress, double amount, String status) {
        this.txId        = txId;
        this.fromAddress = fromAddress;
        this.toAddress   = toAddress;
        this.amount      = amount;
        this.status      = status;
    }

    public String getTxId()                 { return txId; }
    public void   setTxId(String v)         { this.txId = v; }
    public String getFromAddress()          { return fromAddress; }
    public void   setFromAddress(String v)  { this.fromAddress = v; }
    public String getToAddress()            { return toAddress; }
    public void   setToAddress(String v)    { this.toAddress = v; }
    public double getAmount()               { return amount; }
    public void   setAmount(double v)       { this.amount = v; }
    public String getStatus()               { return status; }
    public void   setStatus(String v)       { this.status = v; }
}
