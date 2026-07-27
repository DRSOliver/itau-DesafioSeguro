package com.desafio.seguro.entrypoint.api;

import com.desafio.seguro.application.port.in.InsuranceCalculationPort;
import com.desafio.seguro.application.service.CalculateInsuranceCommand;
import com.desafio.seguro.domain.model.UF;
import com.desafio.seguro.entrypoint.dto.request.InsuranceQuoteRequest;
import com.desafio.seguro.entrypoint.dto.response.InsuranceQuoteResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class InsuranceDefaultApiTest {

    @Mock
    private InsuranceCalculationPort insuranceCalculationPort;

    @Captor
    private ArgumentCaptor<CalculateInsuranceCommand> commandCaptor;

    private InsuranceDefaultApi api;

    @BeforeEach
    void setUp() {
        api = new InsuranceDefaultApi(insuranceCalculationPort);
    }

    @Test
    void shouldMapRequestToCommandAndBuildResponseFromPortResult() {
        InsuranceQuoteRequest request = InsuranceQuoteRequest.builder()
                .customer(InsuranceQuoteRequest.Customer.builder()
                        .name("Joao")
                        .document("123.456.789-10")
                        .birthday("1990-07-10")
                        .location(UF.MG)
                        .vehicleValue(BigDecimal.valueOf(70000))
                        .build())
                .build();
        BigDecimal calculatedValue = BigDecimal.valueOf(2800);
        given(insuranceCalculationPort.execute(any())).willReturn(calculatedValue);

        InsuranceQuoteResponse response = api.execute(request);

        verify(insuranceCalculationPort).execute(commandCaptor.capture());
        CalculateInsuranceCommand command = commandCaptor.getValue();
        assertThat(command.name()).isEqualTo("Joao");
        assertThat(command.document()).isEqualTo("123.456.789-10");
        assertThat(command.birthday()).isEqualTo("1990-07-10");
        assertThat(command.location()).isEqualTo(UF.MG);
        assertThat(command.vehicleValue()).isEqualByComparingTo(BigDecimal.valueOf(70000));

        assertThat(response.customer().name()).isEqualTo("Joao");
        assertThat(response.customer().location()).isEqualTo(UF.MG);
        assertThat(response.customer().value()).isEqualByComparingTo(calculatedValue);
    }
}
