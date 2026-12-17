package br.com.fiap.oficina.auth;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CpfValidatorTest {

    @ParameterizedTest
    @ValueSource(strings = {"52998224725", "529.982.247-25", "12345678909", "123.456.789-09"})
    void aceitaCpfValido(String cpf) {
        assertTrue(CpfValidator.isValido(cpf));
    }

    @ParameterizedTest
    @ValueSource(strings = {"52998224726", "11111111111", "123", "", "abcdefghijk"})
    void recusaCpfInvalido(String cpf) {
        assertFalse(CpfValidator.isValido(cpf));
    }

    @Test
    void recusaNulo() {
        assertFalse(CpfValidator.isValido(null));
    }
}
