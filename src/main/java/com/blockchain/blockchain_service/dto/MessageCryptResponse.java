package com.blockchain.blockchain_service.dto;

public class MessageCryptResponse {
    private String address;
    private String originalMessage;
    private String signature;
    private String algorithm;

    public MessageCryptResponse() {}
    public MessageCryptResponse(String address, String originalMessage,
                                 String signature, String algorithm) {
        this.address         = address;
        this.originalMessage = originalMessage;
        this.signature       = signature;
        this.algorithm       = algorithm;
    }

    public String getAddress()                  { return address; }
    public void   setAddress(String v)          { this.address = v; }
    public String getOriginalMessage()          { return originalMessage; }
    public void   setOriginalMessage(String v)  { this.originalMessage = v; }
    public String getSignature()                { return signature; }
    public void   setSignature(String v)        { this.signature = v; }
    public String getAlgorithm()                { return algorithm; }
    public void   setAlgorithm(String v)        { this.algorithm = v; }
}
