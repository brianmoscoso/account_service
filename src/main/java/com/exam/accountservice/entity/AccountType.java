package com.exam.accountservice.entity;

/**
 * Supported account types. The enum constant names are the codes clients send ("S" / "C").
 */
public enum AccountType {
    S("Savings"),
    C("Checking");

    private final String description;

    AccountType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
