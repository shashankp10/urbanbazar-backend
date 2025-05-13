package com.bootcamp.urbanbazaar.enums;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public enum StandardParam {
    BRAND("brand"),
    NAME("name"),
    IS_CANCELLABLE("isCancellable"),
    IS_RETURNABLE("isReturnable"),
    MIN_PRICE("minPrice"),
    MAX_PRICE("maxPrice");

    private final String paramName;

    StandardParam(String paramName) {
        this.paramName = paramName;
    }

    public String getParamName() {
        return paramName;
    }

    public static Set<String> getAllParamNames() {
        return Arrays.stream(values())
                .map(StandardParam::getParamName)
                .collect(Collectors.toSet());
    }
}
