package com.mueve.app.conductor.conductor.command.presentaridentidad;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorMadre;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorRepositorio;
import com.mueve.app.conductor.conductor.command.shared.domain.TipoDocumentoConductor;
import com.mueve.app.conductor.conductor.command.shared.domain.exception.DniDeConductorYaRegistradoException;
import com.mueve.app.conductor.conductor.command.shared.domain.exception.IdentidadYaVerificadaException;
import com.mueve.app.conductor.shared.domain.archivo.AlmacenDeArchivos;
import com.mueve.app.conductor.shared.domain.archivo.ArchivoDeDocumento;
import com.mueve.app.conductor.shared.domain.archivo.ArchivoMadre;
import com.mueve.app.conductor.shared.domain.archivo.ArchivoRecibido;
import com.mueve.app.conductor.shared.domain.revision.PresentacionId;
import com.mueve.app.conductor.shared.domain.vo.IdentidadVO;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PresentarIdentidadHandlerTest {

    private final ConductorRepositorio conductorRepositorio = mock(ConductorRepositorio.class);
    private final AlmacenDeArchivos almacen = mock(AlmacenDeArchivos.class);
    private final PresentarIdentidadHandler handler =
            new PresentarIdentidadHandler(conductorRepositorio, almacen, ConductorMadre.RELOJ);

    private final UsuarioId usuarioId = UsuarioId.nuevo();
    private final IdentidadVO identidad = ConductorMadre.unaIdentidad();

    private PresentarIdentidadCommand unaPresentacion(byte[] dorso) {
        return new PresentarIdentidadCommand(usuarioId.valor(), identidad.getDni().getValor(),
                identidad.getCuil().getValor(), ArchivoMadre.unaFoto(), dorso);
    }

    private Conductor yaRegistrado() {
        Conductor conductor = ConductorMadre.unConductorRecienRegistrado(usuarioId);
        when(conductorRepositorio.buscarPorUsuarioId(usuarioId)).thenReturn(Optional.of(conductor));
        return conductor;
    }

    @Test
    void debeRegistrarAlConductorConSuIdentidadYGuardarLasFotos() {
        PresentacionId presentacionId = handler.presentarIdentidad(unaPresentacion(ArchivoMadre.unaFoto()));

        ArgumentCaptor<Conductor> guardado = ArgumentCaptor.forClass(Conductor.class);
        verify(conductorRepositorio).guardar(guardado.capture());
        Conductor conductor = guardado.getValue();
        assertThat(conductor.getUsuarioId()).isEqualTo(usuarioId);
        assertThat(conductor.getIdentidad()).isEqualTo(identidad);
        assertThat(conductor.getHistorialIdentidad().ultima().orElseThrow().getId()).isEqualTo(presentacionId);

        ArgumentCaptor<ArchivoRecibido> fotos = ArgumentCaptor.forClass(ArchivoRecibido.class);
        verify(almacen, times(2)).guardar(fotos.capture());
        assertThat(fotos.getAllValues()).extracting(ArchivoRecibido::getReferencia)
                .containsExactlyElementsOf(conductor.getHistorialIdentidad().ultima().orElseThrow().getArchivos());
    }

    @Test
    void alCorregirUnaIdentidadPendienteDescartaLasFotosAnteriores() {
        Conductor conductor = yaRegistrado();
        List<ArchivoDeDocumento> anteriores = conductor.getHistorialIdentidad().archivosPorReemplazar();

        handler.presentarIdentidad(unaPresentacion(ArchivoMadre.unaFoto()));

        assertThat(conductor.getIdentidad()).isEqualTo(identidad);
        verify(conductorRepositorio).guardar(conductor);
        anteriores.forEach(anterior -> verify(almacen).descartar(anterior));
    }

    @Test
    void debeRechazarUnDniDeOtroConductor() {
        when(conductorRepositorio.existeConDni(identidad.getDni())).thenReturn(true);

        assertThatThrownBy(() -> handler.presentarIdentidad(unaPresentacion(ArchivoMadre.unaFoto())))
                .isInstanceOf(DniDeConductorYaRegistradoException.class);
        verify(conductorRepositorio, never()).guardar(any());
        verifyNoInteractions(almacen);
    }

    @Test
    void puedeVolverAPresentarSuPropioDni() {
        Conductor conductor = yaRegistrado();
        IdentidadVO propia = conductor.getIdentidad();
        when(conductorRepositorio.existeConDni(propia.getDni())).thenReturn(true);

        handler.presentarIdentidad(new PresentarIdentidadCommand(usuarioId.valor(), propia.getDni().getValor(),
                propia.getCuil().getValor(), ArchivoMadre.unaFoto(), ArchivoMadre.unaFoto()));

        verify(conductorRepositorio).guardar(conductor);
    }

    @Test
    void noCambiaUnaIdentidadAprobada() {
        ConductorMadre.aprobar(yaRegistrado(), TipoDocumentoConductor.IDENTIDAD);

        assertThatThrownBy(() -> handler.presentarIdentidad(unaPresentacion(ArchivoMadre.unaFoto())))
                .isInstanceOf(IdentidadYaVerificadaException.class);
        verifyNoInteractions(almacen);
    }

    @Test
    void debeRechazarUnArchivoQueNoEsUnaFotoNiUnPdf() {
        assertThatThrownBy(() -> handler.presentarIdentidad(unaPresentacion("texto suelto".getBytes())))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("dorso");
        verifyNoInteractions(conductorRepositorio, almacen);
    }
}
