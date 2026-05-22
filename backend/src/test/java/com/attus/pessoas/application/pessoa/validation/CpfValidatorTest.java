package com.attus.pessoas.application.pessoa.validation;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CpfValidatorTest {

    @Test
    void deveAceitarCpfValidoComOuSemMascara() {
        assertThat(CpfValidator.isValid("529.982.247-25")).isTrue();
        assertThat(CpfValidator.isValid("52998224725")).isTrue();
    }

    @Test
    void deveRejeitarCpfComDigitoVerificadorInvalido() {
        assertThat(CpfValidator.isValid("52998224726")).isFalse();
    }

    @Test
    void deveRejeitarCpfComTodosDigitosIguais() {
        assertThat(CpfValidator.isValid("11111111111")).isFalse();
    }
}
