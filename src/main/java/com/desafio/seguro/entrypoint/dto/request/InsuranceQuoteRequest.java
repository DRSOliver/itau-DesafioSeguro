package com.desafio.seguro.entrypoint.dto.request;

import com.desafio.seguro.domain.model.UF;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record InsuranceQuoteRequest(
        @Valid @NotNull Customer customer
) {

    @Builder
    public record Customer(
            @NotBlank String name,
            @NotBlank String document,
            @NotBlank String birthday,
            @NotNull UF location,
            @NotNull @PositiveOrZero @JsonProperty("vehicle_value") BigDecimal vehicleValue
    ) {
    }
}
