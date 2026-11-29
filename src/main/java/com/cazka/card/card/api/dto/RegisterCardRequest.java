package com.cazka.card.card.api.dto;

public class RegisterCardRequest {

    private String uidHash;

    public RegisterCardRequest() {}

    public RegisterCardRequest(String uidHash) {
        this.uidHash = uidHash;
    }

    public String getUidHash() {
        return uidHash;
    }

    public void setUidHash(String uidHash) {
        this.uidHash = uidHash;
    }

    @Override
    public String toString() {
        return "RegisterCardRequest{redacted}";
    }
}
