package com.mueve.app.conductor.vehiculo.command.shared.domain;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorMadre;
import com.mueve.app.conductor.shared.domain.exception.RenovacionDeDocumentoInvalidaException;
import com.mueve.app.conductor.shared.domain.exception.RevisionDeDocumentoPropioException;
import com.mueve.app.conductor.shared.domain.revision.CausaDeRechazo;
import com.mueve.app.conductor.shared.domain.revision.EstadoDeRevision;
import com.mueve.app.conductor.shared.domain.revision.MotivoDeRechazoVO;
import com.mueve.app.conductor.shared.domain.revision.PresentacionId;
import com.mueve.app.conductor.shared.domain.revision.Revisor;
import com.mueve.app.conductor.shared.domain.vo.PatenteVO;
import com.mueve.app.conductor.shared.domain.vo.RevisionTecnicaVO;
import com.mueve.app.conductor.shared.domain.vo.SeguroObligatorioVO;
import com.mueve.app.conductor.shared.domain.vo.TipoRevisionTecnica;
import com.mueve.app.conductor.shared.domain.vo.TipoVehiculo;
import com.mueve.app.conductor.vehiculo.command.shared.domain.evento.DocumentoDeVehiculoPresentado;
import com.mueve.app.conductor.vehiculo.command.shared.domain.evento.DocumentoDeVehiculoRevisado;
import com.mueve.app.conductor.vehiculo.command.shared.domain.evento.VehiculoRegistrado;
import com.mueve.app.conductor.vehiculo.command.shared.domain.exception.VehiculoNoCompatibleConLicenciaException;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static com.mueve.app.conductor.conductor.command.shared.domain.ConductorMadre.HOY;
import static com.mueve.app.conductor.conductor.command.shared.domain.ConductorMadre.RELOJ;
import static com.mueve.app.conductor.conductor.command.shared.domain.ConductorMadre.REVISOR;
import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.A_1_2;
import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.B_1;
import static com.mueve.app.conductor.vehiculo.command.shared.domain.TipoDocumentoVehiculo.CEDULA;
import static com.mueve.app.conductor.vehiculo.command.shared.domain.TipoDocumentoVehiculo.REVISION_TECNICA;
import static com.mueve.app.conductor.vehiculo.command.shared.domain.TipoDocumentoVehiculo.SEGURO;
import static com.mueve.app.conductor.vehiculo.command.shared.domain.VehiculoMadre.aprobar;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class VehiculoTest {

    private static final SeguroObligatorioVO SEGURO_NUEVO =
            SeguroObligatorioVO.of("Sancor Seguros", "POL-777", LocalDate.of(2028, 3, 31));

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
                TipoVehiculo.AUTO, VehiculoMadre.unasCaracteristicas(), VehiculoMadre.unaDocumentacion(), RELOJ))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("patente");
        assertThatThrownBy(() -> Vehiculo.registrarPara(VehiculoId.nuevo(), conductor, PatenteVO.of("AB123CD"),
                TipoVehiculo.MOTOCICLETA, VehiculoMadre.unasCaracteristicas(), VehiculoMadre.unaDocumentacion(), RELOJ))
                .isInstanceOf(ValorInvalidoException.class);

        Vehiculo moto = Vehiculo.registrarPara(VehiculoId.nuevo(), conductor, VehiculoMadre.unaPatenteDeMoto(),
                TipoVehiculo.MOTOCICLETA, VehiculoMadre.unasCaracteristicas(), VehiculoMadre.unaDocumentacion(), RELOJ);
        assertThat(moto.getTipo()).isEqualTo(TipoVehiculo.MOTOCICLETA);
    }

    @Test
    void soloEstaEnReglaConLosTresDocumentosAprobadosYVigentes() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(B_1);
        Vehiculo vehiculo = VehiculoMadre.unAutoDe(conductor);
        assertThat(vehiculo.estaEnReglaEn(HOY)).isFalse();

        aprobar(vehiculo, conductor, SEGURO);
        aprobar(vehiculo, conductor, REVISION_TECNICA);
        assertThat(vehiculo.estaEnReglaEn(HOY)).isFalse();

        aprobar(vehiculo, conductor, CEDULA);
        assertThat(vehiculo.estaEnReglaEn(VehiculoMadre.VENCIMIENTO_SEGURO)).isTrue();
        assertThat(vehiculo.estaEnReglaEn(VehiculoMadre.VENCIMIENTO_SEGURO.plusDays(1))).isFalse();
    }

    @Test
    void elSeguroRenovadoValeCuandoSeAprueba() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(B_1);
        Vehiculo vehiculo = VehiculoMadre.unAutoEnReglaDe(conductor);
        LocalDate despues = VehiculoMadre.VENCIMIENTO_SEGURO.plusDays(1);

        vehiculo.presentarSeguro(SEGURO_NUEVO, RELOJ);
        assertThat(vehiculo.estaEnReglaEn(HOY)).isTrue();
        assertThat(vehiculo.estaEnReglaEn(despues)).isFalse();

        aprobar(vehiculo, conductor, SEGURO);
        assertThat(vehiculo.estaEnReglaEn(despues)).isTrue();
        assertThat(vehiculo.extraerEventos()).satisfiesExactly(
                presentado -> assertThat(presentado).isInstanceOf(DocumentoDeVehiculoPresentado.class),
                revisado -> assertThat(revisado).isInstanceOfSatisfying(DocumentoDeVehiculoRevisado.class, evento -> {
                    assertThat(evento.tipo()).isEqualTo(SEGURO);
                    assertThat(evento.resultado()).isEqualTo(EstadoDeRevision.APROBADO);
                }));
    }

    @Test
    void unaPolizaFalsaLoDejaFueraDeRegla() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(B_1);
        Vehiculo vehiculo = VehiculoMadre.unAutoEnReglaDe(conductor);
        vehiculo.presentarSeguro(SEGURO_NUEVO, RELOJ);

        vehiculo.rechazarDocumento(SEGURO, vehiculo.getHistorialSeguro().ultima().orElseThrow().getId(), conductor, REVISOR,
                MotivoDeRechazoVO.por(CausaDeRechazo.NO_AUTENTICO), RELOJ);

        assertThat(vehiculo.estaEnReglaEn(HOY)).isFalse();
    }

    @Test
    void renovarExigeUnVencimientoPosteriorAlAprobado() {
        Vehiculo vehiculo = VehiculoMadre.unAutoEnReglaDe(ConductorMadre.unConductorHabilitado(B_1));

        assertThatThrownBy(() -> vehiculo.presentarSeguro(
                SeguroObligatorioVO.of("Sancor Seguros", "POL-777", VehiculoMadre.VENCIMIENTO_SEGURO), RELOJ))
                .isInstanceOf(RenovacionDeDocumentoInvalidaException.class);
        assertThatThrownBy(() -> vehiculo.presentarRevisionTecnica(
                RevisionTecnicaVO.of(TipoRevisionTecnica.VTV, VehiculoMadre.VENCIMIENTO_VTV), RELOJ))
                .isInstanceOf(RenovacionDeDocumentoInvalidaException.class);
    }

    @Test
    void suConductorNoRevisaSusDocumentos() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(B_1);
        Vehiculo vehiculo = VehiculoMadre.unAutoDe(conductor);
        PresentacionId cedula = vehiculo.getHistorialCedula().ultima().orElseThrow().getId();

        assertThatThrownBy(() -> vehiculo.aprobarDocumento(CEDULA, cedula, conductor, Revisor.persona(conductor.getUsuarioId()), RELOJ))
                .isInstanceOf(RevisionDeDocumentoPropioException.class);
        Conductor otro = ConductorMadre.unConductorHabilitado(B_1);
        assertThatThrownBy(() -> vehiculo.aprobarDocumento(CEDULA, cedula, otro, Revisor.persona(conductor.getUsuarioId()), RELOJ))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("conductor");
    }

    @Test
    void unDocumentoDelVehiculoNoSeRechazaPorAntecedentes() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(B_1);
        Vehiculo vehiculo = VehiculoMadre.unAutoDe(conductor);

        assertThatThrownBy(() -> vehiculo.rechazarDocumento(CEDULA, vehiculo.getHistorialCedula().ultima().orElseThrow().getId(),
                conductor, REVISOR, MotivoDeRechazoVO.por(CausaDeRechazo.REGISTRA_ANTECEDENTES), RELOJ))
                .isInstanceOf(ValorInvalidoException.class);
    }

    @Test
    void indicaSiPuedeCargarUnPeso() {
        Vehiculo vehiculo = VehiculoMadre.unAutoDe(ConductorMadre.unConductorHabilitado(B_1)); // 650 kg

        assertThat(vehiculo.puedeCargar(650)).isTrue();
        assertThat(vehiculo.puedeCargar(651)).isFalse();
    }
}
