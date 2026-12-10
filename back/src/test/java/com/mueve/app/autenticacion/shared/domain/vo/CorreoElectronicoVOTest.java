package com.mueve.app.autenticacion.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorreoElectronicoVOTest {

    @ParameterizedTest
    @ValueSource(strings = {"ana@mueve.com", "ana.gomez+envios@sub.mueve.com.co", "a_b-c@dominio.io"})
    void debeAceptarCorreosValidos(String correo) {
        assertThat(CorreoElectronicoVO.of(correo).getValor()).isEqualTo(correo);
    }

    @Test
    void debeGuardarseEnMinusculasYSinEspacios() {
        assertThat(CorreoElectronicoVO.of("  Ana.Gomez@Mueve.COM ").getValor()).isEqualTo("ana.gomez@mueve.com");
    }

    @Test
    void dosCorreosQueSoloDifierenEnMayusculasSonIguales() {
        assertThat(CorreoElectronicoVO.of("ANA@mueve.com")).isEqualTo(CorreoElectronicoVO.of("ana@MUEVE.com"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"ana", "ana@", "@mueve.com", "ana@mueve", "ana@@mueve.com", "ana mueve@x.com", "ana@-mueve.com"})
    void debeRechazarCorreosInvalidos(String correo) {
        assertThatThrownBy(() -> CorreoElectronicoVO.of(correo))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("correoElectronico");
    }

    @Test
    void debeRechazarCorreosDemasiadoLargos() {
        String largo = "a".repeat(250) + "@x.co";
        assertThatThrownBy(() -> CorreoElectronicoVO.of(largo)).isInstanceOf(ValorInvalidoException.class);
    }
}
