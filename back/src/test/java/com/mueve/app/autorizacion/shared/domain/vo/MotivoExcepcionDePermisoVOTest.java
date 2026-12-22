package com.mueve.app.autorizacion.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MotivoExcepcionDePermisoVOTest {

    @Test
    void debeNormalizarElMotivo() {
        assertThat(MotivoExcepcionDePermisoVO.of("  Tres cancelaciones   seguidas ").getValor())
                .isEqualTo("Tres cancelaciones seguidas");
    }

    @Test
    void debeRechazarMotivosMuyCortosVaciosOMuyLargos() {
        assertThatThrownBy(() -> MotivoExcepcionDePermisoVO.of("no")).isInstanceOf(ValorInvalidoException.class);
        assertThatThrownBy(() -> MotivoExcepcionDePermisoVO.of(" ")).isInstanceOf(ValorInvalidoException.class);
        assertThatThrownBy(() -> MotivoExcepcionDePermisoVO.of(null)).isInstanceOf(ValorInvalidoException.class);
        assertThatThrownBy(() -> MotivoExcepcionDePermisoVO.of("x".repeat(MotivoExcepcionDePermisoVO.MAX + 1)))
                .isInstanceOf(ValorInvalidoException.class);
    }

    @Test
    void dosMotivosConElMismoTextoSonIguales() {
        assertThat(MotivoExcepcionDePermisoVO.of("Reclamo en revisión"))
                .isEqualTo(MotivoExcepcionDePermisoVO.of(" Reclamo  en revisión"));
    }
}
