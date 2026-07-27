package com.desafio.seguro.application.service;

import com.desafio.seguro.domain.model.Customer;
import com.desafio.seguro.domain.model.UF;
import com.desafio.seguro.domain.model.Vehicle;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class CalculateInsuranceServiceTest {

    private final CalculateInsuranceService service = new CalculateInsuranceService();

    @ParameterizedTest(name = "location={0}, vehicleValue={1} -> expected={2}")
    @CsvSource({
            "SP,   0,      0.00",
            "SP,   70000,  3500.00",
            "SP,   50000,  2500.00",
            "RJ,   70000,  2800.00",
            "MG,   50000,  2000.00",
            "RJ,   80000,  4400.00",
            "SP,   80000,  4400.00",
            "MG,   99999,  5499.945",
            "RJ,   100000, 6000.00",
            "SP,   100000, 6000.00",
            "MG,   150000, 9000.00"
    })
    void shouldCalculateInsuranceValueAccordingToRateRules(UF location, BigDecimal vehicleValue, BigDecimal expected) {
        Customer customer = customerFor(location, vehicleValue);

        BigDecimal result = service.execute(customer);

        assertThat(result).isEqualByComparingTo(expected);
    }

    private Customer customerFor(UF location, BigDecimal vehicleValue) {
        return Customer.builder()
                .name("Teste")
                .document("000.000.000-00")
                .birthday("1990-01-01")
                .location(location)
                .vehicle(Vehicle.builder().value(vehicleValue).build())
                .build();
    }
}
