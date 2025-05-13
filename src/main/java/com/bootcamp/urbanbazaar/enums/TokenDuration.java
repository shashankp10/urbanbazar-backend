package com.bootcamp.urbanbazaar.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TokenDuration {
    ACTIVATION_TOKEN(180), // 180
    RESET_PASSWORD_TOKEN(15),
    ACCESS_TOKEN(15),
    REFRESH_TOKEN(1440); //1440

    private final int durationMinutes;

}

