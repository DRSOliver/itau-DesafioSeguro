package com.desafio.seguro.infra.usecase;

import com.desafio.seguro.application.port.out.InsuranceRepositoryPort;
import com.desafio.seguro.application.service.CalculateInsuranceCommand;
import com.desafio.seguro.domain.model.UF;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class CalculateInsuranceUseCaseTest {

    @Mock
    private InsuranceRepositoryPort insuranceRepositoryPort;

    private CalculateInsuranceUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CalculateInsuranceUseCase(insuranceRepositoryPort);
    }

    @Test
    void shouldDelegateExecutionToRepositoryPortAndReturnItsResult() {
        CalculateInsuranceCommand command = CalculateInsuranceCommand.with(
                "Teste", "123.456.789-10", "1990-01-01", UF.MG, BigDecimal.valueOf(70000));
        BigDecimal expected = BigDecimal.valueOf(2800);
        given(insuranceRepositoryPort.execute(command)).willReturn(expected);

        BigDecimal result = useCase.execute(command);

        assertThat(result).isEqualByComparingTo(expected);
        verify(insuranceRepositoryPort).execute(command);
    }
}
