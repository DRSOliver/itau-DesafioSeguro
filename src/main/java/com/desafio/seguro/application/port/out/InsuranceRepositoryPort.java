package com.desafio.seguro.application.port.out;

import com.desafio.seguro.application.service.CalculateInsuranceCommand;

import java.math.BigDecimal;

public interface InsuranceRepositoryPort {
    BigDecimal execute(CalculateInsuranceCommand command);
}
