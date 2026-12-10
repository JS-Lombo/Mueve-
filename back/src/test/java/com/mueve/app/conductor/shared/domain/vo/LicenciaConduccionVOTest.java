package com.mueve.app.conductor.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static com.mueve.app.conductor.shared.domain.vo.CategoriaLicencia.A2;
import static com.mueve.app.conductor.shared.domain.vo.CategoriaLicencia.B1;
import static com.mueve.app.conductor.shared.domain.vo.CategoriaLicencia.C2;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LicenciaConduccionVOTest {

    private static final LocalDate VENCE = LocalDate.of(2030, 1, 1);

    @Test
    void normalizaElNumeroYConservaLasCategorias() {
        LicenciaConduccionVO licencia = LicenciaConduccionVO.of("1.020.304.050", Set.of(B1, A2), VENCE);

        assertThat(licencia.getNumero()).isEqualTo("1020304050");
        assertThat(licencia.getCategorias()).containsExactly(A2, B1);
    }

    @Test
    void habilitaSegunElTipoDeVehiculo() {
        LicenciaConduccionVO licencia = LicenciaConduccionVO.of("1020304050", Set.of(C2), VENCE);

        assertThat(licencia.habilitaPara(TipoVehiculo.CAMION)).isTrue();
        assertThat(licencia.habilitaPara(TipoVehiculo.CARRO)).isFalse();
        assertThat(licencia.habilitaPara(TipoVehiculo.MOTOCICLETA)).isFalse();
    }

    @Test
    void estaVigenteHastaElDiaDeVencimientoInclusive() {
        LicenciaConduccionVO licencia = LicenciaConduccionVO.of("1020304050", Set.of(B1), VENCE);

        assertThat(licencia.estaVigenteEn(VENCE)).isTrue();
        assertThat(licencia.estaVigenteEn(VENCE.plusDays(1))).isFalse();
    }

    @Test
    void validaNumeroCategoriasYVencimiento() {
        assertThatThrownBy(() -> LicenciaConduccionVO.of("12AB45", Set.of(B1), VENCE))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("numeroLicencia");
        assertThatThrownBy(() -> LicenciaConduccionVO.of("1020304050", Set.of(), VENCE))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("categoriasLicencia");
        assertThatThrownBy(() -> LicenciaConduccionVO.of("1020304050", Set.of(B1), null))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("vencimientoLicencia");
    }

    @Test
    void lasCategoriasNoSePuedenModificarDesdeAfuera() {
        LicenciaConduccionVO licencia = LicenciaConduccionVO.of("1020304050", Set.of(B1), VENCE);

        assertThatThrownBy(() -> licencia.getCategorias().add(A2)).isInstanceOf(UnsupportedOperationException.class);
    }
}
