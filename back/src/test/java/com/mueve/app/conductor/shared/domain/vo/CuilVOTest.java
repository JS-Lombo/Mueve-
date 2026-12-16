package com.mueve.app.conductor.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CuilVOTest {

    @ParameterizedTest
    @ValueSource(strings = {"20-12345678-6", "27-23456789-1", "20012345675", "24 12345678 1", "20-30111222-0"})
    void aceptaCuilsValidos(String cuil) {
        assertThat(CuilVO.of(cuil).getValor()).hasSize(11).containsOnlyDigits();
    }

    @Test
    void seGuardaSinGuionesYSeImprimeConGuiones() {
        CuilVO cuil = CuilVO.of("20-12345678-6");

        assertThat(cuil.getValor()).isEqualTo("20123456786");
        assertThat(cuil).hasToString("20-12345678-6");
    }

    @Test
    void correspondeAlDniQueContiene() {
        assertThat(CuilVO.of("20-12345678-6").correspondeA(DniVO.of("12.345.678"))).isTrue();
        assertThat(CuilVO.of("20-01234567-5").correspondeA(DniVO.of("1.234.567"))).isTrue();
        assertThat(CuilVO.of("20-12345678-6").correspondeA(DniVO.of("12345679"))).isFalse();
    }

    @Test
    void rechazaUnDigitoVerificadorIncorrecto() {
        assertThatThrownBy(() -> CuilVO.of("20-12345678-5"))
                .isInstanceOf(ValorInvalidoException.class)
                .hasMessageContaining("dígito verificador");
    }

    @Test
    void rechazaPrefijosQueNoSonDePersonas() {
        assertThatThrownBy(() -> CuilVO.of("30-12345678-1"))
                .isInstanceOf(ValorInvalidoException.class)
                .hasMessageContaining("20, 23, 24 o 27");
    }

    @ParameterizedTest
    @ValueSource(strings = {" ", "2012345678", "201234567860", "20-1234567A-6"})
    void rechazaFormatosInvalidos(String cuil) {
        assertThatThrownBy(() -> CuilVO.of(cuil)).isInstanceOf(ValorInvalidoException.class);
    }
}
