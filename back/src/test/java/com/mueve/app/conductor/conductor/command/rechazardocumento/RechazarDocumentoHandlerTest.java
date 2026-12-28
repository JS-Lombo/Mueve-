package com.mueve.app.conductor.conductor.command.rechazardocumento;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorMadre;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorRepositorio;
import com.mueve.app.conductor.conductor.command.shared.domain.exception.ConductorNoEncontradoException;
import com.mueve.app.conductor.shared.domain.exception.RevisionDeDocumentoPropioException;
import com.mueve.app.conductor.shared.domain.revision.CausaDeRechazo;
import com.mueve.app.conductor.shared.domain.revision.MotivoDeRechazoVO;
import com.mueve.app.conductor.shared.domain.revision.Revisor;
import com.mueve.app.conductor.shared.domain.vo.LicenciaConducirVO;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

import static com.mueve.app.conductor.conductor.command.shared.domain.TipoDocumentoConductor.LICENCIA;
import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.B_1;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RechazarDocumentoHandlerTest {

    private final ConductorRepositorio conductorRepositorio = mock(ConductorRepositorio.class);
    private final RechazarDocumentoHandler handler =
            new RechazarDocumentoHandler(conductorRepositorio, ConductorMadre.RELOJ);

    private final UsuarioId revisor = UsuarioId.nuevo();

    private Conductor guardado(Conductor conductor) {
        when(conductorRepositorio.buscarPorId(conductor.getId())).thenReturn(Optional.of(conductor));
        return conductor;
    }

    private static RechazarDocumentoCommand unRechazoDeLaLicenciaDe(Conductor conductor, UsuarioId revisorId,
                                                                    CausaDeRechazo causa, String detalle) {
        return new RechazarDocumentoCommand(conductor.getId().valor(), LICENCIA,
                conductor.getHistorialLicencia().ultima().orElseThrow().getId().valor(), revisorId.valor(), causa,
                detalle);
    }

    @Test
    void debeRechazarConElMotivoYQuienLoReviso() {
        Conductor conductor = guardado(ConductorMadre.unConductorPendiente(B_1));

        handler.rechazarDocumento(unRechazoDeLaLicenciaDe(conductor, revisor, CausaDeRechazo.ILEGIBLE, null));

        var revisada = conductor.getHistorialLicencia().ultima().orElseThrow();
        assertThat(revisada.getMotivoDeRechazo()).contains(MotivoDeRechazoVO.por(CausaDeRechazo.ILEGIBLE));
        assertThat(revisada.getRevisadoPor()).contains(Revisor.persona(revisor));
        verify(conductorRepositorio).guardar(conductor);
    }

    @Test
    void unRechazoGraveImpideHacerEnvios() {
        Conductor conductor = guardado(ConductorMadre.unConductorHabilitado(B_1));
        conductor.presentarLicencia(LicenciaConducirVO.of("1020304050", Set.of(B_1), LocalDate.of(2040, 1, 1)),
                ConductorMadre.unosArchivos(), ConductorMadre.RELOJ);

        handler.rechazarDocumento(unRechazoDeLaLicenciaDe(conductor, revisor, CausaDeRechazo.NO_AUTENTICO, null));

        assertThat(conductor.puedeRealizarEnviosEn(ConductorMadre.HOY)).isFalse();
    }

    @Test
    void otraCausaExigeExplicarla() {
        Conductor conductor = guardado(ConductorMadre.unConductorPendiente(B_1));

        assertThatThrownBy(() -> handler.rechazarDocumento(
                unRechazoDeLaLicenciaDe(conductor, revisor, CausaDeRechazo.OTRA, " ")))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("detalleDeRechazo");
        verify(conductorRepositorio, never()).guardar(any());
    }

    @Test
    void debeRechazarUnConductorInexistente() {
        Conductor inexistente = ConductorMadre.unConductorPendiente(B_1);

        assertThatThrownBy(() -> handler.rechazarDocumento(
                unRechazoDeLaLicenciaDe(inexistente, revisor, CausaDeRechazo.ILEGIBLE, null)))
                .isInstanceOf(ConductorNoEncontradoException.class);
    }

    @Test
    void nadieRechazaSuPropioDocumento() {
        Conductor conductor = guardado(ConductorMadre.unConductorPendiente(B_1));

        assertThatThrownBy(() -> handler.rechazarDocumento(
                unRechazoDeLaLicenciaDe(conductor, conductor.getUsuarioId(), CausaDeRechazo.ILEGIBLE, null)))
                .isInstanceOf(RevisionDeDocumentoPropioException.class);
        verify(conductorRepositorio, never()).guardar(any());
    }
}
