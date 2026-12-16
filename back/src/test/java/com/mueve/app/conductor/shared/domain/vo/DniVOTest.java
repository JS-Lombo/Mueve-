package com.mueve.app.conductor.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DniVOTest {

    @Test
    void quitaPuntosYEspacios() {
        assertThat(DniVO.of(" 12.345.678 ").getValor()).isEqualTo("12345678");
        assertThat(DniVO.of("1.234.567").getValor()).isEqualTo("1234567");
    }

    @Test
    void completaConCerosHastaOchoDigitos() {
        assertThat(DniVO.of("1234567").conOchoDigitos()).isEqualTo("01234567");
        assertThat(DniVO.of("01234567")).isEqualTo(DniVO.of("1234567"));
    }

    @ParameterizedTest
    @ValueSource(strings = {" ", "123456", "123456789", "12A45678", "00000000"})
    void rechazaDnisInvalidos(String dni) {
        assertThatThrownBy(() -> DniVO.of(dni)).isInstanceOf(ValorInvalidoException.class);
    }

    @Test
    void rechazaNulo() {
        assertThatThrownBy(() -> DniVO.of(null)).isInstanceOf(ValorInvalidoException.class);
    }
}
