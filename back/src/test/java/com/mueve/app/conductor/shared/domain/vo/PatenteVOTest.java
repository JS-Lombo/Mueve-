package com.mueve.app.conductor.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PatenteVOTest {

    @ParameterizedTest
    @CsvSource({
            "abc123, ABC123, false",
            "'AB 123 CD', AB123CD, false",
            "123-abc, 123ABC, true",
            "a123bcd, A123BCD, true"
    })
    void normalizaYReconoceSiEsDeMotocicleta(String entrada, String esperada, boolean esMoto) {
        PatenteVO patente = PatenteVO.of(entrada);

        assertThat(patente.getValor()).isEqualTo(esperada);
        assertThat(patente.esDeMotocicleta()).isEqualTo(esMoto);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"AB1234", "ABCD12", "ABC12D", "AB12CD", "1234ABC", "A12BCD", "ABC1234"})
    void rechazaFormatosInvalidos(String patente) {
        assertThatThrownBy(() -> PatenteVO.of(patente))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("patente");
    }
}
