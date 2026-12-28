package com.mueve.app.conductor.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class IdentidadVOTest {

    private static final CuilVO CUIL = CuilVO.of("20-12345678-6");

    @Test
    void elCuilDebeCorresponderAlDni() {
        assertThatThrownBy(() -> IdentidadVO.of(DniVO.of("23456789"), CUIL))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("cuil");
    }

    @Test
    void seReconstruyeDesdeElCuilYNoVence() {
        IdentidadVO identidad = IdentidadVO.of(DniVO.of("12.345.678"), CUIL);

        assertThat(IdentidadVO.deCuil(CUIL)).isEqualTo(identidad);
        assertThat(identidad.estaVigenteEn(LocalDate.of(2100, 1, 1))).isTrue();
    }
}
