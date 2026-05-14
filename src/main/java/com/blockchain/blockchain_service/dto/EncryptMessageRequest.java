package com.blockchain.blockchain_service.dto;

public class EncryptMessageRequest {
    private String address;
    private String message;

    public EncryptMessageRequest() {}

    public String getAddress()          { return address; }
    public void   setAddress(String v)  { this.address = v; }
    public String getMessage()          { return message; }
    public void   setMessage(String v)  { this.message = v; }
}
