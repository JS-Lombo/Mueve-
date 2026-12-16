package com.mueve.app.conductor.vehiculo.command.shared.domain;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorMadre;
import com.mueve.app.conductor.shared.domain.exception.RenovacionDeDocumentoInvalidaException;
import com.mueve.app.conductor.shared.domain.vo.PatenteVO;
import com.mueve.app.conductor.shared.domain.vo.RevisionTecnicaVO;
import com.mueve.app.conductor.shared.domain.vo.SeguroObligatorioVO;
import com.mueve.app.conductor.shared.domain.vo.TipoRevisionTecnica;
import com.mueve.app.conductor.shared.domain.vo.TipoVehiculo;
import com.mueve.app.conductor.vehiculo.command.shared.domain.evento.VehiculoRegistrado;
import com.mueve.app.conductor.vehiculo.command.shared.domain.exception.VehiculoNoCompatibleConLicenciaException;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.A_1_2;
import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.B_1;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class VehiculoTest {

    @Test
    void seRegistraParaElConductorYEmiteEvento() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(B_1);

        Vehiculo vehiculo = VehiculoMadre.unAutoDe(conductor);

        assertThat(vehiculo.getConductorId()).isEqualTo(conductor.getId());
        assertThat(vehiculo.esNuevo()).isTrue();
        assertThat(vehiculo.extraerEventos())
                .singleElement()
                .isInstanceOfSatisfying(VehiculoRegistrado.class,
                        evento -> assertThat(evento.patente()).isEqualTo(vehiculo.getPatente().getValor()));
    }

    @Test
    void noSePuedeRegistrarUnVehiculoQueLaLicenciaNoPermite() {
        Conductor motociclista = ConductorMadre.unConductorHabilitado(A_1_2);

        assertThatThrownBy(() -> VehiculoMadre.unAutoDe(motociclista))
                .isInstanceOf(VehiculoNoCompatibleConLicenciaException.class)
                .hasMessageContaining("AUTO");
    }

    @Test
    void elFormatoDeLaPatenteDebeCorresponderAlTipo() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(A_1_2, B_1);

        assertThatThrownBy(() -> Vehiculo.registrarPara(VehiculoId.nuevo(), conductor, PatenteVO.of("A123BCD"),
                TipoVehiculo.AUTO, VehiculoMadre.unasCaracteristicas(), VehiculoMadre.unaDocumentacion()))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("patente");
        assertThatThrownBy(() -> Vehiculo.registrarPara(VehiculoId.nuevo(), conductor, PatenteVO.of("AB123CD"),
                TipoVehiculo.MOTOCICLETA, VehiculoMadre.unasCaracteristicas(), VehiculoMadre.unaDocumentacion()))
                .isInstanceOf(ValorInvalidoException.class);

        Vehiculo moto = Vehiculo.registrarPara(VehiculoId.nuevo(), conductor, VehiculoMadre.unaPatenteDeMoto(),
                TipoVehiculo.MOTOCICLETA, VehiculoMadre.unasCaracteristicas(), VehiculoMadre.unaDocumentacion());
        assertThat(moto.getTipo()).isEqualTo(TipoVehiculo.MOTOCICLETA);
    }

    @Test
    void estaEnReglaMientrasSeguroYRevisionTecnicaEstenVigentes() {
        Vehiculo vehiculo = VehiculoMadre.unAutoDe(ConductorMadre.unConductorHabilitado(B_1));

        assertThat(vehiculo.estaEnReglaEn(VehiculoMadre.VENCIMIENTO_SEGURO)).isTrue();
        assertThat(vehiculo.estaEnReglaEn(VehiculoMadre.VENCIMIENTO_SEGURO.plusDays(1))).isFalse();
    }

    @Test
    void renovarSeguroYRevisionTecnicaExtiendeLaVigencia() {
        Vehiculo vehiculo = VehiculoMadre.unAutoDe(ConductorMadre.unConductorHabilitado(B_1));
        SeguroObligatorioVO nuevoSeguro = SeguroObligatorioVO.of("Sancor Seguros", "POL-777", LocalDate.of(2028, 3, 31));

        vehiculo.renovarSeguro(nuevoSeguro);

        assertThat(vehiculo.estaEnReglaEn(VehiculoMadre.VENCIMIENTO_SEGURO.plusDays(1))).isTrue();
        assertThat(vehiculo.estaEnReglaEn(VehiculoMadre.VENCIMIENTO_VTV.plusDays(1))).isFalse();
        assertThat(vehiculo.getDocumentacion().getSeguro()).isEqualTo(nuevoSeguro);

        vehiculo.renovarRevisionTecnica(RevisionTecnicaVO.of(TipoRevisionTecnica.VTV, LocalDate.of(2028, 8, 15)));
        assertThat(vehiculo.estaEnReglaEn(LocalDate.of(2028, 3, 1))).isTrue();
    }

    @Test
    void noSePuedeRenovarConUnaFechaQueNoSeaPosterior() {
        Vehiculo vehiculo = VehiculoMadre.unAutoDe(ConductorMadre.unConductorHabilitado(B_1));

        assertThatThrownBy(() -> vehiculo.renovarSeguro(
                SeguroObligatorioVO.of("Sancor Seguros", "POL-777", VehiculoMadre.VENCIMIENTO_SEGURO)))
                .isInstanceOf(RenovacionDeDocumentoInvalidaException.class);
        assertThatThrownBy(() -> vehiculo.renovarRevisionTecnica(
                RevisionTecnicaVO.of(TipoRevisionTecnica.VTV, LocalDate.of(2020, 1, 1))))
                .isInstanceOf(RenovacionDeDocumentoInvalidaException.class);
    }

    @Test
    void indicaSiPuedeCargarUnPeso() {
        Vehiculo vehiculo = VehiculoMadre.unAutoDe(ConductorMadre.unConductorHabilitado(B_1)); // 650 kg

        assertThat(vehiculo.puedeCargar(650)).isTrue();
        assertThat(vehiculo.puedeCargar(651)).isFalse();
    }
}
