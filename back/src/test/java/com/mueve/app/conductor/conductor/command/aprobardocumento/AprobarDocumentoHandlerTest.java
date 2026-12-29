package com.mueve.app.conductor.conductor.command.aprobardocumento;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorMadre;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorRepositorio;
import com.mueve.app.conductor.conductor.command.shared.domain.exception.ConductorNoEncontradoException;
import com.mueve.app.conductor.shared.domain.exception.DocumentoSinRevisionPendienteException;
import com.mueve.app.conductor.shared.domain.exception.RevisionDeDocumentoPropioException;
import com.mueve.app.conductor.shared.domain.revision.PresentacionId;
import com.mueve.app.conductor.shared.domain.revision.Revisor;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static com.mueve.app.conductor.conductor.command.shared.domain.TipoDocumentoConductor.LICENCIA;
import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.B_1;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AprobarDocumentoHandlerTest {

    private final ConductorRepositorio conductorRepositorio = mock(ConductorRepositorio.class);
    private final AprobarDocumentoHandler handler =
            new AprobarDocumentoHandler(conductorRepositorio, ConductorMadre.RELOJ);

    private final UsuarioId revisor = UsuarioId.nuevo();
    private final Conductor conductor = ConductorMadre.unConductorPendiente(B_1);
    private final PresentacionId licencia = conductor.getHistorialLicencia().ultima().orElseThrow().getId();

    private AprobarDocumentoCommand unaAprobacionDe(PresentacionId presentacionId, UsuarioId revisorId) {
        return new AprobarDocumentoCommand(conductor.getId().valor(), LICENCIA, presentacionId.valor(),
                revisorId.valor());
    }

    private void existeElConductor() {
        when(conductorRepositorio.buscarPorId(conductor.getId())).thenReturn(Optional.of(conductor));
    }

    @Test
    void debeAprobarEsaPresentacionYGuardarQuienLaReviso() {
        existeElConductor();

        handler.aprobarDocumento(unaAprobacionDe(licencia, revisor));

        assertThat(conductor.getHistorialLicencia().estaAlDiaEn(ConductorMadre.HOY)).isTrue();
        assertThat(conductor.getHistorialLicencia().ultima().orElseThrow().getRevisadoPor())
                .contains(Revisor.persona(revisor));
        assertThat(conductor.getHistorialIdentidad().estaPendiente()).isTrue();
        verify(conductorRepositorio).guardar(conductor);
    }

    @Test
    void debeRechazarUnConductorInexistente() {
        assertThatThrownBy(() -> handler.aprobarDocumento(unaAprobacionDe(licencia, revisor)))
                .isInstanceOf(ConductorNoEncontradoException.class);
    }

    @Test
    void noApruebaOtraPresentacion() {
        existeElConductor();

        assertThatThrownBy(() -> handler.aprobarDocumento(unaAprobacionDe(PresentacionId.nuevo(), revisor)))
                .isInstanceOf(DocumentoSinRevisionPendienteException.class);
        verify(conductorRepositorio, never()).guardar(any());
    }

    @Test
    void nadieApruebaSuPropioDocumento() {
        existeElConductor();

        assertThatThrownBy(() -> handler.aprobarDocumento(unaAprobacionDe(licencia, conductor.getUsuarioId())))
                .isInstanceOf(RevisionDeDocumentoPropioException.class);
        verify(conductorRepositorio, never()).guardar(any());
    }
}
