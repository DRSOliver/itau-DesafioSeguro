package com.desafio.seguro.application.port.in;

import com.desafio.seguro.application.service.CalculateInsuranceCommand;

import java.math.BigDecimal;

public interface InsuranceCalculationPort {
    BigDecimal execute(CalculateInsuranceCommand command);
}
