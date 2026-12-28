package com.mueve.app.conductor.shared.domain.revision;

import com.mueve.app.conductor.shared.domain.archivo.ArchivoDeDocumento;
import com.mueve.app.conductor.shared.domain.archivo.ArchivoMadre;
import com.mueve.app.conductor.shared.domain.exception.DocumentoSinRevisionPendienteException;
import com.mueve.app.conductor.shared.domain.exception.DocumentoVencidoException;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HistorialDeDocumentoTest {

    private record Papel(String numero, LocalDate vence) implements DocumentoVerificable {

        @Override
        public String nombre() {
            return "el papel";
        }

        @Override
        public boolean estaVigenteEn(LocalDate fecha) {
            return !fecha.isAfter(vence);
        }
    }

    private static final LocalDate HOY = LocalDate.of(2026, 12, 28);
    private static final Clock RELOJ = relojEn(HOY);
    private static final Revisor REVISOR = Revisor.persona(UsuarioId.nuevo());
    private static final Papel VIEJO = new Papel("viejo", HOY.plusDays(10));
    private static final Papel NUEVO = new Papel("nuevo", HOY.plusYears(1));

    private static Clock relojEn(LocalDate fecha) {
        return Clock.fixed(fecha.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
    }

    private static HistorialDeDocumento<Papel> aprobada(HistorialDeDocumento<Papel> historial) {
        return historial.aprobar(historial.ultima().orElseThrow().getId(), REVISOR, RELOJ);
    }

    private static HistorialDeDocumento<Papel> rechazada(HistorialDeDocumento<Papel> historial, CausaDeRechazo causa) {
        return historial.rechazar(historial.ultima().orElseThrow().getId(), REVISOR, MotivoDeRechazoVO.por(causa), RELOJ);
    }

    @Test
    void unDocumentoNoValeHastaQueSeAprueba() {
        HistorialDeDocumento<Papel> presentado = HistorialDeDocumento.iniciarCon(VIEJO, RELOJ);
        assertThat(presentado.estaPendiente()).isTrue();
        assertThat(presentado.aprobado()).isEmpty();
        assertThat(presentado.estaAlDiaEn(HOY)).isFalse();

        HistorialDeDocumento<Papel> aprobado = aprobada(presentado);

        assertThat(aprobado.aprobado()).contains(VIEJO);
        assertThat(aprobado.estaAlDiaEn(VIEJO.vence())).isTrue();
        assertThat(aprobado.estaAlDiaEn(VIEJO.vence().plusDays(1))).isFalse();
        assertThat(aprobado.ultima().orElseThrow().getRevisadoPor()).contains(REVISOR);
        assertThat(aprobado.ultima().orElseThrow().getRevisadoEn()).contains(RELOJ.instant());
    }

    @Test
    void alRenovarloSigueValiendoElAnteriorHastaAprobarElNuevo() {
        HistorialDeDocumento<Papel> renovado = aprobada(HistorialDeDocumento.iniciarCon(VIEJO, RELOJ)).presentar(NUEVO, RELOJ);
        assertThat(renovado.aprobado()).contains(VIEJO);

        assertThat(aprobada(renovado).aprobado()).contains(NUEVO);
        assertThat(rechazada(renovado, CausaDeRechazo.ILEGIBLE).aprobado()).contains(VIEJO);
        assertThat(aprobada(renovado).getPresentaciones()).hasSize(2);
    }

    @Test
    void unRechazoGraveDejaSinEfectoElAnteriorHastaAprobarOtro() {
        HistorialDeDocumento<Papel> falso = rechazada(
                aprobada(HistorialDeDocumento.iniciarCon(VIEJO, RELOJ)).presentar(NUEVO, RELOJ), CausaDeRechazo.NO_AUTENTICO);
        assertThat(falso.aprobado()).isEmpty();
        assertThat(falso.tieneRechazoSinResolverPor(CausaDeRechazo.NO_AUTENTICO)).isTrue();

        HistorialDeDocumento<Papel> otraVezRechazado = rechazada(falso.presentar(NUEVO, RELOJ), CausaDeRechazo.ILEGIBLE);
        assertThat(otraVezRechazado.aprobado()).isEmpty();
        assertThat(otraVezRechazado.tieneRechazoSinResolverPor(CausaDeRechazo.NO_AUTENTICO)).isTrue();

        HistorialDeDocumento<Papel> resuelto = aprobada(otraVezRechazado.presentar(NUEVO, RELOJ));
        assertThat(resuelto.aprobado()).contains(NUEVO);
        assertThat(resuelto.tieneRechazoSinResolverPor(CausaDeRechazo.NO_AUTENTICO)).isFalse();
    }

    @Test
    void siSeReemplazaMientrasSeRevisaLaRevisionNoSeAplicaAlNuevo() {
        HistorialDeDocumento<Papel> original = HistorialDeDocumento.iniciarCon(VIEJO, RELOJ);
        HistorialDeDocumento<Papel> reemplazado = original.presentar(NUEVO, RELOJ);
        PresentacionId vistaPorElRevisor = original.ultima().orElseThrow().getId();

        assertThat(reemplazado.getPresentaciones()).hasSize(1);
        assertThatThrownBy(() -> reemplazado.aprobar(vistaPorElRevisor, REVISOR, RELOJ))
                .isInstanceOf(DocumentoSinRevisionPendienteException.class);
        assertThat(reemplazado.aprobado()).isEmpty();
    }

    @Test
    void unaPresentacionSeRevisaUnaSolaVez() {
        HistorialDeDocumento<Papel> aprobado = aprobada(HistorialDeDocumento.iniciarCon(VIEJO, RELOJ));

        assertThatThrownBy(() -> rechazada(aprobado, CausaDeRechazo.ILEGIBLE))
                .isInstanceOf(DocumentoSinRevisionPendienteException.class);
    }

    @Test
    void noSePresentaNiSeApruebaUnDocumentoVencido() {
        Clock despues = relojEn(VIEJO.vence().plusDays(1));
        HistorialDeDocumento<Papel> presentado = HistorialDeDocumento.iniciarCon(VIEJO, RELOJ);

        assertThatThrownBy(() -> HistorialDeDocumento.iniciarCon(VIEJO, despues)).isInstanceOf(DocumentoVencidoException.class);
        assertThatThrownBy(() -> presentado.presentar(VIEJO, despues)).isInstanceOf(DocumentoVencidoException.class);
        assertThatThrownBy(() -> presentado.aprobar(presentado.ultima().orElseThrow().getId(), REVISOR, despues))
                .isInstanceOf(DocumentoVencidoException.class);
    }

    @Test
    void reconstituirExigeDatosDeRevisionCoherentes() {
        assertThatThrownBy(() -> Presentacion.reconstituir(PresentacionId.nuevo(), VIEJO, List.of(), RELOJ.instant(),
                EstadoDeRevision.APROBADO, null, null, null)).isInstanceOf(ValorInvalidoException.class);
        assertThatThrownBy(() -> Presentacion.reconstituir(PresentacionId.nuevo(), VIEJO, List.of(), RELOJ.instant(),
                EstadoDeRevision.RECHAZADO, REVISOR, RELOJ.instant(), null)).isInstanceOf(ValorInvalidoException.class);
    }

    @Test
    void unDocumentoSinPresentarNoValeNiSePuedeRevisar() {
        HistorialDeDocumento<Papel> vacio = HistorialDeDocumento.vacio();

        assertThat(vacio.ultima()).isEmpty();
        assertThat(vacio.estaPendiente()).isFalse();
        assertThat(vacio.estaAlDiaEn(HOY)).isFalse();
        assertThatThrownBy(() -> vacio.aprobar(PresentacionId.nuevo(), REVISOR, RELOJ))
                .isInstanceOf(DocumentoSinRevisionPendienteException.class);
    }

    @Test
    void soloSeReemplazanLosArchivosDeUnaPresentacionPendiente() {
        ArchivoDeDocumento foto = ArchivoMadre.unaReferencia();
        HistorialDeDocumento<Papel> pendiente = HistorialDeDocumento.<Papel>vacio().presentar(VIEJO, List.of(foto), RELOJ);

        assertThat(pendiente.archivosPorReemplazar()).containsExactly(foto);
        assertThat(aprobada(pendiente).archivosPorReemplazar()).isEmpty();
        assertThat(aprobada(pendiente).ultima().orElseThrow().getArchivos()).containsExactly(foto);
    }
}
