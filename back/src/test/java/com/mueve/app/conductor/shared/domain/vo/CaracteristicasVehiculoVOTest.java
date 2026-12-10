package com.mueve.app.conductor.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CaracteristicasVehiculoVOTest {

    private static final Clock EN_2026 = Clock.fixed(Instant.parse("2026-12-10T12:00:00Z"), ZoneOffset.UTC);

    @Test
    void aceptaUnModeloDelAnioSiguiente() {
        CaracteristicasVehiculoVO caracteristicas =
                CaracteristicasVehiculoVO.of(" Chevrolet ", "N300", "Rojo", 2027, 700, EN_2026);

        assertThat(caracteristicas.getMarca()).isEqualTo("Chevrolet");
        assertThat(caracteristicas.getAnioModelo()).isEqualTo(2027);
    }

    @Test
    void rechazaAniosFueraDeRango() {
        assertThatThrownBy(() -> CaracteristicasVehiculoVO.of("Chevrolet", "N300", "Rojo", 2028, 700, EN_2026))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("anioModelo");
        assertThatThrownBy(() -> CaracteristicasVehiculoVO.of("Chevrolet", "N300", "Rojo", 1969, 700, EN_2026))
                .isInstanceOf(ValorInvalidoException.class);
    }

    @Test
    void rechazaCapacidadDeCargaInvalida() {
        assertThatThrownBy(() -> CaracteristicasVehiculoVO.of("Chevrolet", "N300", "Rojo", 2020, 0, EN_2026))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("capacidadCargaKg");
        assertThatThrownBy(() -> CaracteristicasVehiculoVO.of("Chevrolet", "N300", "Rojo", 2020, 40_001, EN_2026))
                .isInstanceOf(ValorInvalidoException.class);
    }

    @Test
    void marcaLineaYColorSonObligatorios() {
        assertThatThrownBy(() -> CaracteristicasVehiculoVO.of(" ", "N300", "Rojo", 2020, 700, EN_2026))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("marca");
        assertThatThrownBy(() -> CaracteristicasVehiculoVO.of("Chevrolet", "N300", null, 2020, 700, EN_2026))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("color");
    }
}
