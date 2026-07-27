package com.desafio.seguro.entrypoint.dto.response;

import com.desafio.seguro.domain.model.UF;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record InsuranceQuoteResponse(
        Customer customer
) {

    @Builder
    public record Customer(
            String name,
            UF location,
            BigDecimal value
    ) {
    }
}
