package com.bootcamp.urbanbazaar.exception.customException;

public class InvalidTokenException extends RuntimeException {
  public InvalidTokenException(String message) {
    super(message);
  }
}
