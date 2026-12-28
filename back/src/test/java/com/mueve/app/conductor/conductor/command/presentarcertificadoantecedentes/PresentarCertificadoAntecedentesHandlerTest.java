package com.mueve.app.conductor.conductor.command.presentarcertificadoantecedentes;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorMadre;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorRepositorio;
import com.mueve.app.conductor.conductor.command.shared.domain.exception.ConductorNoRegistradoException;
import com.mueve.app.conductor.shared.domain.archivo.AlmacenDeArchivos;
import com.mueve.app.conductor.shared.domain.archivo.ArchivoDeDocumento;
import com.mueve.app.conductor.shared.domain.archivo.ArchivoMadre;
import com.mueve.app.conductor.shared.domain.archivo.TipoDeArchivo;
import com.mueve.app.conductor.shared.domain.exception.RenovacionDeDocumentoInvalidaException;
import com.mueve.app.conductor.shared.domain.revision.PresentacionId;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.B_1;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PresentarCertificadoAntecedentesHandlerTest {

    private static final LocalDate EMISION = LocalDate.of(2026, 12, 1);

    private final ConductorRepositorio conductorRepositorio = mock(ConductorRepositorio.class);
    private final AlmacenDeArchivos almacen = mock(AlmacenDeArchivos.class);
    private final PresentarCertificadoAntecedentesHandler handler =
            new PresentarCertificadoAntecedentesHandler(conductorRepositorio, almacen, ConductorMadre.RELOJ);

    private Conductor guardado(Conductor conductor) {
        when(conductorRepositorio.buscarPorUsuarioId(conductor.getUsuarioId())).thenReturn(Optional.of(conductor));
        return conductor;
    }

    private static PresentarCertificadoAntecedentesCommand unaPresentacionDe(UsuarioId usuarioId, LocalDate emision,
                                                                     byte[] certificado) {
        return new PresentarCertificadoAntecedentesCommand(usuarioId.valor(), "RNR-123456", emision, certificado);
    }

    @Test
    void debeAgregarElCertificadoAlLegajoYGuardarElPdf() {
        Conductor conductor = guardado(ConductorMadre.unConductorRecienRegistrado(UsuarioId.nuevo()));

        PresentacionId presentacionId = handler.presentarCertificadoAntecedentes(
                unaPresentacionDe(conductor.getUsuarioId(), EMISION, ArchivoMadre.unPdf()));

        var presentada = conductor.getHistorialCertificadoAntecedentes().ultima().orElseThrow();
        assertThat(presentada.getId()).isEqualTo(presentacionId);
        assertThat(presentada.getDocumento().getFechaEmision()).isEqualTo(EMISION);
        assertThat(presentada.getArchivos()).singleElement()
                .extracting(ArchivoDeDocumento::tipo).isEqualTo(TipoDeArchivo.PDF);
        verify(conductorRepositorio).guardar(conductor);
        verify(almacen).guardar(any());
    }

    @Test
    void siReemplazaUnoPendienteDescartaSuArchivo() {
        Conductor conductor = guardado(ConductorMadre.unConductorPendiente(B_1));
        List<ArchivoDeDocumento> anteriores = conductor.getHistorialCertificadoAntecedentes().archivosPorReemplazar();

        handler.presentarCertificadoAntecedentes(
                unaPresentacionDe(conductor.getUsuarioId(), EMISION, ArchivoMadre.unPdf()));

        assertThat(anteriores).isNotEmpty().allSatisfy(anterior -> verify(almacen).descartar(anterior));
    }

    @Test
    void debeRechazarUnaFotoDelCertificado() {
        assertThatThrownBy(() -> handler.presentarCertificadoAntecedentes(
                unaPresentacionDe(UsuarioId.nuevo(), EMISION, ArchivoMadre.unaFoto())))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("certificado");
        verifyNoInteractions(conductorRepositorio, almacen);
    }

    @Test
    void debeExigirQueAntesPresenteSuIdentidad() {
        assertThatThrownBy(() -> handler.presentarCertificadoAntecedentes(
                unaPresentacionDe(UsuarioId.nuevo(), EMISION, ArchivoMadre.unPdf())))
                .isInstanceOf(ConductorNoRegistradoException.class);
        verifyNoInteractions(almacen);
    }

    @Test
    void paraRenovarDebeSerPosteriorAlAprobado() {
        Conductor conductor = guardado(ConductorMadre.unConductorHabilitado(B_1));

        assertThatThrownBy(() -> handler.presentarCertificadoAntecedentes(unaPresentacionDe(conductor.getUsuarioId(),
                ConductorMadre.EMISION_CERTIFICADO, ArchivoMadre.unPdf())))
                .isInstanceOf(RenovacionDeDocumentoInvalidaException.class);
        verify(conductorRepositorio, never()).guardar(any());
        verifyNoInteractions(almacen);
    }
}
