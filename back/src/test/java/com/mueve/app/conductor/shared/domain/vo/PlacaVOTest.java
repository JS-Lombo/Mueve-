package com.mueve.app.conductor.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PlacaVOTest {

    @ParameterizedTest
    @CsvSource({
            "abc123, ABC123, false",
            "'ABC 123', ABC123, false",
            "abc-12d, ABC12D, true",
            "ABC12, ABC12, true"
    })
    void normalizaYReconoceSiEsDeMotocicleta(String entrada, String esperada, boolean esMoto) {
        PlacaVO placa = PlacaVO.of(entrada);

        assertThat(placa.getValor()).isEqualTo(esperada);
        assertThat(placa.esDeMotocicleta()).isEqualTo(esMoto);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"AB1234", "ABCD12", "123ABC", "ABC1234", "AB12C"})
    void rechazaFormatosInvalidos(String placa) {
        assertThatThrownBy(() -> PlacaVO.of(placa))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("placa");
    }
}
