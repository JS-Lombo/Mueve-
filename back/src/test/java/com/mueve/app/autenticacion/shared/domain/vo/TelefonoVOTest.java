package com.mueve.app.autenticacion.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TelefonoVOTest {

    @ParameterizedTest
    @CsvSource({
            "'(+57) 300-123 4567', +573001234567",
            "3001234567, 3001234567",
            "6011234, 6011234"
    })
    void debeNormalizarTelefonosValidos(String entrada, String esperado) {
        assertThat(TelefonoVO.of(entrada).getValor()).isEqualTo(esperado);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"123456", "1234567890123456", "300ABC4567", "++573001234567", "57+3001234567"})
    void debeRechazarTelefonosInvalidos(String telefono) {
        assertThatThrownBy(() -> TelefonoVO.of(telefono))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("telefono");
    }
}
