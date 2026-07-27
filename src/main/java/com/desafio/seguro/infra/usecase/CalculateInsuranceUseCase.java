package com.desafio.seguro.infra.usecase;

import com.desafio.seguro.application.port.in.InsuranceCalculationPort;
import com.desafio.seguro.application.port.out.InsuranceRepositoryPort;
import com.desafio.seguro.application.service.CalculateInsuranceCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class CalculateInsuranceUseCase implements InsuranceCalculationPort {

    private final InsuranceRepositoryPort insuranceRepositoryPort;

    @Override
    public BigDecimal execute(CalculateInsuranceCommand command) {
        return insuranceRepositoryPort.execute(command);
    }
}
