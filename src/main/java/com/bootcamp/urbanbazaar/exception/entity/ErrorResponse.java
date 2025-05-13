package com.bootcamp.urbanbazaar.exception.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class ErrorResponse{
    private int statusCode;
    private String message;
}
