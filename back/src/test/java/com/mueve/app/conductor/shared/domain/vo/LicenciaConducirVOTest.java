package com.mueve.app.conductor.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.A_1_2;
import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.B_1;
import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.C_2;
import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.E_1;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LicenciaConducirVOTest {

    private static final LocalDate VENCE = LocalDate.of(2030, 1, 1);

    @Test
    void normalizaElNumeroYConservaLasClases() {
        LicenciaConducirVO licencia = LicenciaConducirVO.of("12.345.678", Set.of(B_1, A_1_2), VENCE);

        assertThat(licencia.getNumero()).isEqualTo("12345678");
        assertThat(licencia.getClases()).containsExactly(A_1_2, B_1);
    }

    @Test
    void lasClasesSeImprimenConElCodigoDeLaLicencia() {
        assertThat(B_1).hasToString("B.1");
        assertThat(A_1_2.getCodigo()).isEqualTo("A.1.2");
    }

    @Test
    void laClaseCHabilitaCamionesYTambienLosVehiculosDeLaClaseB() {
        LicenciaConducirVO licencia = LicenciaConducirVO.of("12345678", Set.of(C_2), VENCE);

        assertThat(licencia.habilitaPara(TipoVehiculo.CAMION)).isTrue();
        assertThat(licencia.habilitaPara(TipoVehiculo.AUTO)).isTrue();
        assertThat(licencia.habilitaPara(TipoVehiculo.CAMIONETA)).isTrue();
        assertThat(licencia.habilitaPara(TipoVehiculo.MOTOCICLETA)).isFalse();
    }

    @Test
    void laClaseBNoHabilitaCamionesNiMotos() {
        LicenciaConducirVO licencia = LicenciaConducirVO.of("12345678", Set.of(B_1), VENCE);

        assertThat(licencia.habilitaPara(TipoVehiculo.AUTO)).isTrue();
        assertThat(licencia.habilitaPara(TipoVehiculo.CAMION)).isFalse();
        assertThat(licencia.habilitaPara(TipoVehiculo.MOTOCICLETA)).isFalse();
    }

    @Test
    void laClaseEHabilitaCamiones() {
        assertThat(LicenciaConducirVO.of("12345678", Set.of(E_1), VENCE).habilitaPara(TipoVehiculo.CAMION)).isTrue();
    }

    @Test
    void estaVigenteHastaElDiaDeVencimientoInclusive() {
        LicenciaConducirVO licencia = LicenciaConducirVO.of("12345678", Set.of(B_1), VENCE);

        assertThat(licencia.estaVigenteEn(VENCE)).isTrue();
        assertThat(licencia.estaVigenteEn(VENCE.plusDays(1))).isFalse();
    }

    @Test
    void validaNumeroClasesYVencimiento() {
        assertThatThrownBy(() -> LicenciaConducirVO.of("12AB45", Set.of(B_1), VENCE))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("numeroLicencia");
        assertThatThrownBy(() -> LicenciaConducirVO.of("12345678", Set.of(), VENCE))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("clasesLicencia");
        assertThatThrownBy(() -> LicenciaConducirVO.of("12345678", Set.of(B_1), null))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("vencimientoLicencia");
    }

    @Test
    void lasClasesNoSePuedenModificarDesdeAfuera() {
        LicenciaConducirVO licencia = LicenciaConducirVO.of("12345678", Set.of(B_1), VENCE);

        assertThatThrownBy(() -> licencia.getClases().add(A_1_2)).isInstanceOf(UnsupportedOperationException.class);
    }
}
