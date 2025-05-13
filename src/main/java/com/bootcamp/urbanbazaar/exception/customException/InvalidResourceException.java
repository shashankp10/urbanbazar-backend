package com.bootcamp.urbanbazaar.exception.customException;

public class InvalidResourceException extends RuntimeException {
  public InvalidResourceException(String message) {
    super(message);
  }
}