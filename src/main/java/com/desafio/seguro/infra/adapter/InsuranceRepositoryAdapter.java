package com.desafio.seguro.infra.adapter;

import com.desafio.seguro.application.port.out.InsuranceRepositoryPort;
import com.desafio.seguro.application.service.CalculateInsuranceCommand;
import com.desafio.seguro.application.service.CalculateInsuranceService;
import com.desafio.seguro.domain.model.Customer;
import com.desafio.seguro.domain.model.Vehicle;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class InsuranceRepositoryAdapter implements InsuranceRepositoryPort {

    private final CalculateInsuranceService calculateInsuranceService;

    @Override
    public BigDecimal execute(CalculateInsuranceCommand command) {
        Vehicle vehicle = Vehicle.builder()
                .value(command.vehicleValue())
                .build();

        Customer customer = Customer.builder()
                .name(command.name())
                .document(command.document())
                .birthday(command.birthday())
                .location(command.location())
                .vehicle(vehicle)
                .build();

        return calculateInsuranceService.execute(customer);
    }
}
