package com.mueve.app.autenticacion.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ApellidoUsuarioVOTest {

    @Test
    void debeAceptarApellidosCompuestos() {
        assertThat(ApellidoUsuarioVO.of("  de la   Torre ").getValor()).isEqualTo("de la Torre");
    }

    @Test
    void debeRechazarApellidosInvalidosIndicandoElCampo() {
        assertThatThrownBy(() -> ApellidoUsuarioVO.of("G0mez"))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("apellido");
    }
}
