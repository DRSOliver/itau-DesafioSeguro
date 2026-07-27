package com.desafio.seguro.entrypoint.api;

import com.desafio.seguro.application.port.in.InsuranceCalculationPort;
import com.desafio.seguro.application.service.CalculateInsuranceCommand;
import com.desafio.seguro.entrypoint.dto.request.InsuranceQuoteRequest;
import com.desafio.seguro.entrypoint.dto.response.InsuranceQuoteResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class InsuranceDefaultApi implements InsuranceResource {

    private final InsuranceCalculationPort insuranceCalculationPort;

    @Override
    public InsuranceQuoteResponse execute(InsuranceQuoteRequest request) {
        CalculateInsuranceCommand command = CalculateInsuranceCommand.with(
                request.customer().name(),
                request.customer().document(),
                request.customer().birthday(),
                request.customer().location(),
                request.customer().vehicleValue()
        );

        BigDecimal value = insuranceCalculationPort.execute(command);

        return InsuranceQuoteResponse.builder()
                .customer(InsuranceQuoteResponse.Customer.builder()
                        .name(command.name())
                        .location(command.location())
                        .value(value)
                        .build())
                .build();
    }
}
