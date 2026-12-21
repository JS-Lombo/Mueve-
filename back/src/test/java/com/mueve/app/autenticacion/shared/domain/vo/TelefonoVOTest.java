package com.mueve.app.autenticacion.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TelefonoVOTest {

    @ParameterizedTest
    @CsvSource({
            "'+54 9 11 2345-6789', +5491123456789",
            "+5491123456789, +5491123456789",
            "+541123456789, +5491123456789",
            "5491123456789, +5491123456789",
            "'011 2345-6789', +5491123456789",
            "'(11) 2345-6789', +5491123456789",
            "'0351 456-7890', +5493514567890",
            "'(2944) 15.4321', +5492944154321"
    })
    void guardaElCelularEnFormatoInternacional(String entrada, String esperado) {
        assertThat(TelefonoVO.of(entrada).getValor()).isEqualTo(esperado);
    }

    @Test
    void elMismoCelularEscritoDeDistintasFormasEsElMismoTelefono() {
        assertThat(TelefonoVO.of("011 2345-6789")).isEqualTo(TelefonoVO.of("+54 9 11 2345 6789"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "2345-6789",          // sin código de área
            "011 15 2345-6789",   // con el 15 del formato local
            "+573001234567",      // de otro país
            "+54 9 0 11 2345 6789",
            "4123456789",         // los códigos de área empiezan con 1, 2 o 3
            "11ABC56789",
            "++5491123456789"
    })
    void rechazaLoQueNoEsUnCelularArgentino(String telefono) {
        assertThatThrownBy(() -> TelefonoVO.of(telefono))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("telefono");
    }
}
