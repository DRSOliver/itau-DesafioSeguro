package com.desafio.seguro.domain.model;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Arrays;

public enum UF {
    AC, AL, AP, AM, BA, CE, DF, ES, GO, MA, MT, MS, MG,
    PA, PB, PR, PE, PI, RJ, RN, RS, RO, RR, SC, SP, SE, TO;

    @JsonCreator
    public static UF fromValue(String value) {
        if (value == null) {
            return null;
        }
        try {
            return UF.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "UF inválida: '%s'. Valores aceitos: %s".formatted(value, Arrays.toString(values())));
        }
    }
}
