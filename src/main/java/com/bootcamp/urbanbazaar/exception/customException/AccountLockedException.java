package com.bootcamp.urbanbazaar.exception.customException;

public class AccountLockedException extends RuntimeException{
    public AccountLockedException(String message) {
        super(message);
    }
}
