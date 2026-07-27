package com.desafio.seguro.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

class CustomerTest {

    @Test
    void shouldReturnTrueWhenLocationIsSaoPaulo() {
        Customer customer = Customer.builder().location(UF.SP).build();

        assertThat(customer.isFromSaoPaulo()).isTrue();
    }

    @ParameterizedTest
    @EnumSource(value = UF.class, names = "SP", mode = EnumSource.Mode.EXCLUDE)
    void shouldReturnFalseWhenLocationIsNotSaoPaulo(UF location) {
        Customer customer = Customer.builder().location(location).build();

        assertThat(customer.isFromSaoPaulo()).isFalse();
    }

    @Test
    void shouldReturnFalseWhenLocationIsNull() {
        Customer customer = Customer.builder().location(null).build();

        assertThat(customer.isFromSaoPaulo()).isFalse();
    }
}
