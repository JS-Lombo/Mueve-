package com.mueve.app.conductor.vehiculo.command.shared.domain;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorMadre;
import com.mueve.app.conductor.shared.domain.exception.RenovacionDeDocumentoInvalidaException;
import com.mueve.app.conductor.shared.domain.vo.PlacaVO;
import com.mueve.app.conductor.shared.domain.vo.TipoVehiculo;
import com.mueve.app.conductor.vehiculo.command.shared.domain.evento.VehiculoRegistrado;
import com.mueve.app.conductor.vehiculo.command.shared.domain.exception.VehiculoNoCompatibleConLicenciaException;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static com.mueve.app.conductor.shared.domain.vo.CategoriaLicencia.A2;
import static com.mueve.app.conductor.shared.domain.vo.CategoriaLicencia.B1;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class VehiculoTest {

    @Test
    void seRegistraParaElConductorYEmiteEvento() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(B1);

        Vehiculo vehiculo = VehiculoMadre.unCarroDe(conductor);

        assertThat(vehiculo.getConductorId()).isEqualTo(conductor.getId());
        assertThat(vehiculo.esNuevo()).isTrue();
        assertThat(vehiculo.extraerEventos())
                .singleElement()
                .isInstanceOfSatisfying(VehiculoRegistrado.class,
                        evento -> assertThat(evento.placa()).isEqualTo(vehiculo.getPlaca().getValor()));
    }

    @Test
    void noSePuedeRegistrarUnVehiculoQueLaLicenciaNoPermite() {
        Conductor motociclista = ConductorMadre.unConductorHabilitado(A2);

        assertThatThrownBy(() -> VehiculoMadre.unCarroDe(motociclista))
                .isInstanceOf(VehiculoNoCompatibleConLicenciaException.class)
                .hasMessageContaining("CARRO");
    }

    @Test
    void elFormatoDeLaPlacaDebeCorresponderAlTipo() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(A2, B1);

        assertThatThrownBy(() -> Vehiculo.registrarPara(VehiculoId.nuevo(), conductor, PlacaVO.of("ABC12D"),
                TipoVehiculo.CARRO, VehiculoMadre.unasCaracteristicas(), VehiculoMadre.unaDocumentacion()))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("placa");
        assertThatThrownBy(() -> Vehiculo.registrarPara(VehiculoId.nuevo(), conductor, PlacaVO.of("ABC123"),
                TipoVehiculo.MOTOCICLETA, VehiculoMadre.unasCaracteristicas(), VehiculoMadre.unaDocumentacion()))
                .isInstanceOf(ValorInvalidoException.class);

        Vehiculo moto = Vehiculo.registrarPara(VehiculoId.nuevo(), conductor, PlacaVO.of("ABC12D"),
                TipoVehiculo.MOTOCICLETA, VehiculoMadre.unasCaracteristicas(), VehiculoMadre.unaDocumentacion());
        assertThat(moto.getTipo()).isEqualTo(TipoVehiculo.MOTOCICLETA);
    }

    @Test
    void estaEnReglaMientrasSoatYRevisionEstenVigentes() {
        Vehiculo vehiculo = VehiculoMadre.unCarroDe(ConductorMadre.unConductorHabilitado(B1));

        assertThat(vehiculo.estaEnReglaEn(VehiculoMadre.VENCIMIENTO_SOAT)).isTrue();
        assertThat(vehiculo.estaEnReglaEn(VehiculoMadre.VENCIMIENTO_SOAT.plusDays(1))).isFalse();
    }

    @Test
    void renovarSoatYRevisionExtiendeLaVigencia() {
        Vehiculo vehiculo = VehiculoMadre.unCarroDe(ConductorMadre.unConductorHabilitado(B1));
        LocalDate despuesDelSoat = VehiculoMadre.VENCIMIENTO_SOAT.plusDays(1);

        vehiculo.renovarSoat(LocalDate.of(2028, 3, 31));

        assertThat(vehiculo.estaEnReglaEn(despuesDelSoat)).isTrue();
        assertThat(vehiculo.getDocumentacion().getVencimientoSoat()).isEqualTo(LocalDate.of(2028, 3, 31));

        vehiculo.renovarRevisionTecnicoMecanica(LocalDate.of(2028, 8, 15));
        assertThat(vehiculo.estaEnReglaEn(LocalDate.of(2028, 3, 1))).isTrue();
    }

    @Test
    void noSePuedeRenovarConUnaFechaQueNoSeaPosterior() {
        Vehiculo vehiculo = VehiculoMadre.unCarroDe(ConductorMadre.unConductorHabilitado(B1));

        assertThatThrownBy(() -> vehiculo.renovarSoat(VehiculoMadre.VENCIMIENTO_SOAT))
                .isInstanceOf(RenovacionDeDocumentoInvalidaException.class);
        assertThatThrownBy(() -> vehiculo.renovarRevisionTecnicoMecanica(LocalDate.of(2020, 1, 1)))
                .isInstanceOf(RenovacionDeDocumentoInvalidaException.class);
    }

    @Test
    void indicaSiPuedeCargarUnPeso() {
        Vehiculo vehiculo = VehiculoMadre.unCarroDe(ConductorMadre.unConductorHabilitado(B1)); // 650 kg

        assertThat(vehiculo.puedeCargar(650)).isTrue();
        assertThat(vehiculo.puedeCargar(651)).isFalse();
    }
}
