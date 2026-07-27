package com.desafio.seguro.domain.model;

import lombok.Builder;

@Builder
public record Customer(
        String name,
        String document,
        String birthday,
        UF location,
        Vehicle vehicle
) {

    public boolean isFromSaoPaulo() {
        return location == UF.SP;
    }
}
