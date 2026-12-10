package com.mueve.app.autenticacion.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FechaNacimientoVOTest {

    private static final Clock HOY_10_DIC_2026 = Clock.fixed(Instant.parse("2026-12-10T12:00:00Z"), ZoneOffset.UTC);

    @Test
    void debeAceptarUnaFechaPasada() {
        assertThat(FechaNacimientoVO.of(LocalDate.of(2000, 1, 31), HOY_10_DIC_2026).getValor())
                .isEqualTo(LocalDate.of(2000, 1, 31));
    }

    @Test
    void debeAceptarHoy() {
        assertThat(FechaNacimientoVO.of(LocalDate.of(2026, 12, 10), HOY_10_DIC_2026)).isNotNull();
    }

    @Test
    void debeRechazarFechasFuturas() {
        assertThatThrownBy(() -> FechaNacimientoVO.of(LocalDate.of(2026, 12, 11), HOY_10_DIC_2026))
                .isInstanceOf(ValorInvalidoException.class)
                .hasMessageContaining("futura");
    }

    @Test
    void debeRechazarFechasDeHaceMasDe120Anios() {
        assertThatThrownBy(() -> FechaNacimientoVO.of(LocalDate.of(1906, 12, 9), HOY_10_DIC_2026))
                .isInstanceOf(ValorInvalidoException.class);
    }

    @Test
    void debeRechazarNulo() {
        assertThatThrownBy(() -> FechaNacimientoVO.of(null, HOY_10_DIC_2026))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("fechaNacimiento");
    }

    @Test
    void calculaLaEdadCumplida() {
        FechaNacimientoVO fecha = FechaNacimientoVO.of(LocalDate.of(2008, 12, 11), HOY_10_DIC_2026);

        assertThat(fecha.edadEn(LocalDate.of(2026, 12, 10))).isEqualTo(17);
        assertThat(fecha.edadEn(LocalDate.of(2026, 12, 11))).isEqualTo(18);
    }
}
