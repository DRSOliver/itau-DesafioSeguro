package com.desafio.seguro.infra.adapter;

import com.desafio.seguro.application.service.CalculateInsuranceCommand;
import com.desafio.seguro.application.service.CalculateInsuranceService;
import com.desafio.seguro.domain.model.Customer;
import com.desafio.seguro.domain.model.UF;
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
class InsuranceRepositoryAdapterTest {

    @Mock
    private CalculateInsuranceService calculateInsuranceService;

    @Captor
    private ArgumentCaptor<Customer> customerCaptor;

    private InsuranceRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new InsuranceRepositoryAdapter(calculateInsuranceService);
    }

    @Test
    void shouldMapCommandToCustomerAndDelegateToService() {
        CalculateInsuranceCommand command = CalculateInsuranceCommand.with(
                "Joao", "123.456.789-10", "1990-07-10", UF.MG, BigDecimal.valueOf(70000));
        BigDecimal expected = BigDecimal.valueOf(2800);
        given(calculateInsuranceService.execute(any())).willReturn(expected);

        BigDecimal result = adapter.execute(command);

        assertThat(result).isEqualByComparingTo(expected);
        verify(calculateInsuranceService).execute(customerCaptor.capture());
        Customer mappedCustomer = customerCaptor.getValue();
        assertThat(mappedCustomer.name()).isEqualTo("Joao");
        assertThat(mappedCustomer.document()).isEqualTo("123.456.789-10");
        assertThat(mappedCustomer.birthday()).isEqualTo("1990-07-10");
        assertThat(mappedCustomer.location()).isEqualTo(UF.MG);
        assertThat(mappedCustomer.vehicle().value()).isEqualByComparingTo(BigDecimal.valueOf(70000));
    }
}
