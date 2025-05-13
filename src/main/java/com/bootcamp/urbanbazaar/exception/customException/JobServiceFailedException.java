package com.bootcamp.urbanbazaar.exception.customException;

public class JobServiceFailedException extends RuntimeException {
    public JobServiceFailedException(String message) {
        super(message);
    }
}
