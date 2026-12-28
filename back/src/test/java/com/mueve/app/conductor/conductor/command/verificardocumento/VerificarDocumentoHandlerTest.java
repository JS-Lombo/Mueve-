package com.mueve.app.conductor.conductor.command.verificardocumento;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorMadre;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorRepositorio;
import com.mueve.app.conductor.conductor.command.shared.domain.verificacion.DocumentoPorVerificar;
import com.mueve.app.conductor.conductor.command.shared.domain.verificacion.ResultadoDeVerificacion;
import com.mueve.app.conductor.conductor.command.shared.domain.verificacion.VerificadorDeDocumentos;
import com.mueve.app.conductor.shared.domain.revision.PresentacionId;
import com.mueve.app.conductor.shared.domain.revision.Revisor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;
import java.util.Optional;

import static com.mueve.app.conductor.conductor.command.shared.domain.TipoDocumentoConductor.IDENTIDAD;
import static com.mueve.app.conductor.conductor.command.shared.domain.TipoDocumentoConductor.LICENCIA;
import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.B_1;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class VerificarDocumentoHandlerTest {

    private final ConductorRepositorio conductorRepositorio = mock(ConductorRepositorio.class);
    private final VerificadorDeDocumentos renaper = mock(VerificadorDeDocumentos.class);
    private final Conductor conductor = ConductorMadre.unConductorPendiente(B_1);
    private final PresentacionId identidad = conductor.getHistorialIdentidad().ultima().orElseThrow().getId();
    private VerificarDocumentoHandler handler;

    @BeforeEach
    void prepararVerificador() {
        when(renaper.nombre()).thenReturn("RENAPER");
        when(renaper.documentoQueVerifica()).thenReturn(IDENTIDAD);
        when(conductorRepositorio.buscarPorId(conductor.getId())).thenReturn(Optional.of(conductor));
        handler = new VerificarDocumentoHandler(conductorRepositorio, List.of(renaper), ConductorMadre.RELOJ);
    }

    private void verificarIdentidad(PresentacionId presentacionId) {
        handler.verificarDocumento(
                new VerificarDocumentoCommand(conductor.getId().valor(), IDENTIDAD, presentacionId.valor()));
    }

    @Test
    void siEsValidoLoApruebaElSistema() {
        when(renaper.verificar(new DocumentoPorVerificar(conductor.getIdentidad(), conductor.getIdentidad(),
                conductor.getHistorialIdentidad().ultima().orElseThrow().getArchivos())))
                .thenReturn(ResultadoDeVerificacion.VALIDO);

        verificarIdentidad(identidad);

        assertThat(conductor.getHistorialIdentidad().estaAlDiaEn(ConductorMadre.HOY)).isTrue();
        assertThat(conductor.getHistorialIdentidad().ultima().orElseThrow().getRevisadoPor())
                .contains(Revisor.sistema("RENAPER"));
        verify(conductorRepositorio).guardar(conductor);
    }

    @ParameterizedTest
    @EnumSource(value = ResultadoDeVerificacion.class, names = "VALIDO", mode = EnumSource.Mode.EXCLUDE)
    void siNoEsValidoLoRevisaUnaPersona(ResultadoDeVerificacion resultado) {
        when(renaper.verificar(any())).thenReturn(resultado);

        verificarIdentidad(identidad);

        assertThat(conductor.getHistorialIdentidad().estaPendiente()).isTrue();
        verify(conductorRepositorio, never()).guardar(any());
    }

    @Test
    void siLaFuenteNoRespondeLoRevisaUnaPersona() {
        when(renaper.verificar(any())).thenThrow(new IllegalStateException("sin respuesta"));

        verificarIdentidad(identidad);

        assertThat(conductor.getHistorialIdentidad().estaPendiente()).isTrue();
        verify(conductorRepositorio, never()).guardar(any());
    }

    @Test
    void noConsultaPorUnaPresentacionQueYaNoEsperaRevision() {
        verificarIdentidad(PresentacionId.nuevo());

        verify(renaper, never()).verificar(any());
        verify(conductorRepositorio, never()).guardar(any());
    }

    @Test
    void unDocumentoSinVerificadorQuedaParaUnaPersona() {
        handler.verificarDocumento(new VerificarDocumentoCommand(conductor.getId().valor(), LICENCIA,
                conductor.getHistorialLicencia().ultima().orElseThrow().getId().valor()));

        verifyNoInteractions(conductorRepositorio);
    }

    @Test
    void noAdmiteDosVerificadoresParaElMismoDocumento() {
        List<VerificadorDeDocumentos> repetidos = List.of(renaper, renaper);

        assertThatThrownBy(() -> new VerificarDocumentoHandler(conductorRepositorio, repetidos, ConductorMadre.RELOJ))
                .isInstanceOf(IllegalStateException.class);
    }
}
