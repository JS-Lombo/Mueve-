package com.mueve.app.conductor.conductor.command.presentarlicencia;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorMadre;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorRepositorio;
import com.mueve.app.conductor.conductor.command.shared.domain.exception.ConductorNoRegistradoException;
import com.mueve.app.conductor.conductor.command.shared.domain.exception.LicenciaYaRegistradaException;
import com.mueve.app.conductor.shared.domain.archivo.AlmacenDeArchivos;
import com.mueve.app.conductor.shared.domain.archivo.ArchivoDeDocumento;
import com.mueve.app.conductor.shared.domain.archivo.ArchivoMadre;
import com.mueve.app.conductor.shared.domain.exception.DocumentoVencidoException;
import com.mueve.app.conductor.shared.domain.revision.PresentacionId;
import com.mueve.app.conductor.shared.domain.vo.LicenciaConducirVO;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.B_1;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PresentarLicenciaHandlerTest {

    private static final String NUMERO = "1020304050";
    private static final LocalDate VENCIMIENTO = LocalDate.of(2031, 5, 20);

    private final ConductorRepositorio conductorRepositorio = mock(ConductorRepositorio.class);
    private final AlmacenDeArchivos almacen = mock(AlmacenDeArchivos.class);
    private final PresentarLicenciaHandler handler =
            new PresentarLicenciaHandler(conductorRepositorio, almacen, ConductorMadre.RELOJ);

    private Conductor guardado(Conductor conductor) {
        when(conductorRepositorio.buscarPorUsuarioId(conductor.getUsuarioId())).thenReturn(Optional.of(conductor));
        return conductor;
    }

    private static PresentarLicenciaCommand unaPresentacionDe(UsuarioId usuarioId, LocalDate vencimiento) {
        return new PresentarLicenciaCommand(usuarioId.valor(), NUMERO, Set.of(B_1), vencimiento,
                ArchivoMadre.unaFoto(), ArchivoMadre.unaFoto());
    }

    @Test
    void debeAgregarLaLicenciaAlLegajoYGuardarLasFotos() {
        Conductor conductor = guardado(ConductorMadre.unConductorRecienRegistrado(UsuarioId.nuevo()));

        PresentacionId presentacionId =
                handler.presentarLicencia(unaPresentacionDe(conductor.getUsuarioId(), VENCIMIENTO));

        assertThat(conductor.getLicencia()).contains(LicenciaConducirVO.of(NUMERO, Set.of(B_1), VENCIMIENTO));
        assertThat(conductor.getHistorialLicencia().ultima().orElseThrow().getId()).isEqualTo(presentacionId);
        verify(conductorRepositorio).guardar(conductor);
        verify(almacen, times(2)).guardar(any());
        verify(almacen, never()).descartar(any());
    }

    @Test
    void siReemplazaUnaPendienteDescartaSusFotos() {
        Conductor conductor = guardado(ConductorMadre.unConductorPendiente(B_1));
        List<ArchivoDeDocumento> anteriores = conductor.getHistorialLicencia().archivosPorReemplazar();

        handler.presentarLicencia(unaPresentacionDe(conductor.getUsuarioId(), VENCIMIENTO));

        assertThat(anteriores).hasSize(2).allSatisfy(anterior -> verify(almacen).descartar(anterior));
    }

    @Test
    void alRenovarConservaLasFotosDeLaAprobada() {
        Conductor conductor = guardado(ConductorMadre.unConductorHabilitado(B_1));

        handler.presentarLicencia(unaPresentacionDe(conductor.getUsuarioId(), VENCIMIENTO));

        verify(almacen, never()).descartar(any());
        assertThat(conductor.puedeRealizarEnviosEn(ConductorMadre.HOY)).isTrue();
    }

    @Test
    void debeExigirQueAntesPresenteSuIdentidad() {
        assertThatThrownBy(() -> handler.presentarLicencia(unaPresentacionDe(UsuarioId.nuevo(), VENCIMIENTO)))
                .isInstanceOf(ConductorNoRegistradoException.class);
        verifyNoInteractions(almacen);
    }

    @Test
    void debeRechazarLaLicenciaDeOtroConductor() {
        Conductor conductor = guardado(ConductorMadre.unConductorRecienRegistrado(UsuarioId.nuevo()));
        when(conductorRepositorio.existeConNumeroDeLicencia(NUMERO)).thenReturn(true);

        assertThatThrownBy(() -> handler.presentarLicencia(unaPresentacionDe(conductor.getUsuarioId(), VENCIMIENTO)))
                .isInstanceOf(LicenciaYaRegistradaException.class);
        verify(conductorRepositorio, never()).guardar(any());
        verifyNoInteractions(almacen);
    }

    @Test
    void debeRechazarUnaLicenciaVencida() {
        Conductor conductor = guardado(ConductorMadre.unConductorRecienRegistrado(UsuarioId.nuevo()));

        assertThatThrownBy(() -> handler.presentarLicencia(
                unaPresentacionDe(conductor.getUsuarioId(), ConductorMadre.HOY.minusDays(1))))
                .isInstanceOf(DocumentoVencidoException.class);
        verifyNoInteractions(almacen);
    }
}
