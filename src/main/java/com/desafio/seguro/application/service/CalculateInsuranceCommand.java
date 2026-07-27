package com.desafio.seguro.application.service;

import com.desafio.seguro.domain.model.UF;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record CalculateInsuranceCommand(
        String name,
        String document,
        String birthday,
        UF location,
        BigDecimal vehicleValue
) {

    public static CalculateInsuranceCommand with(String name, String document, String birthday, UF location, BigDecimal vehicleValue) {
        return CalculateInsuranceCommand.builder()
                .name(name)
                .document(document)
                .birthday(birthday)
                .location(location)
                .vehicleValue(vehicleValue)
                .build();
    }
}
