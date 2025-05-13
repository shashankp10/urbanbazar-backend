package com.bootcamp.urbanbazaar.enums;

public enum UserRole {
    ROLE_CUSTOMER,
    ROLE_SELLER,
    ROLE_ADMIN;

    public String getAuthority() {
        return this.name();
    }
}
