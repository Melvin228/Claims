package com.melvin.claims.claim.persistence;

public enum ClaimType {
    MOTOR("MTR", "Motor Claim"),
    PROPERTY("PROP", "Property Claim")

    ;

    private final String code;
    private final String description;

    ClaimType(final String code, final String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

}
