package com.bootcamp.urbanbazaar.exception.entity;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class SuccessResponse {
    private int status;
    private String message;
}
