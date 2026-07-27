package com.desafio.seguro.domain.model;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record Vehicle(
        BigDecimal value
) {
}
