package com.desafio.seguro.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UFTest {

    @ParameterizedTest
    @ValueSource(strings = {"SP", "sp", "Sp", " SP "})
    void shouldParseKnownUfRegardlessOfCaseOrSurroundingSpaces(String value) {
        assertThat(UF.fromValue(value)).isEqualTo(UF.SP);
    }

    @Test
    void shouldReturnNullWhenValueIsNull() {
        assertThat(UF.fromValue(null)).isNull();
    }

    @ParameterizedTest
    @ValueSource(strings = {"XX", "SPX", "BH"})
    void shouldThrowWhenValueIsNotAKnownUf(String value) {
        assertThatThrownBy(() -> UF.fromValue(value))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(value.trim());
    }
}
