package com.mueve.app.conductor.conductor.command.presentaridentidad;

import com.mueve.app.conductor.conductor.command.shared.PruebaDePresentacion;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorMadre;
import com.mueve.app.conductor.shared.domain.archivo.ArchivoDeDocumento;
import com.mueve.app.conductor.shared.domain.archivo.ArchivoMadre;
import com.mueve.app.conductor.shared.domain.revision.Presentacion;
import com.mueve.app.conductor.shared.domain.vo.IdentidadVO;
import com.mueve.app.shared.domain.acceso.PerfilDeAcceso;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PresentarIdentidadControllerIT extends PruebaDePresentacion {

    private final byte[] frente = ArchivoMadre.unaFoto();
    private final byte[] dorso = ArchivoMadre.unPdf();

    private ResultActions presentarIdentidad(UsuarioId usuarioId, IdentidadVO identidad) throws Exception {
        return presentar(usuarioId, multipart(PresentarIdentidadController.RUTA)
                .file(archivo("frente", frente)).file(archivo("dorso", dorso))
                .param("dni", identidad.getDni().getValor()).param("cuil", identidad.getCuil().getValor()));
    }

    @Test
    void debeRegistrarAlConductorYGuardarSusFotos() throws Exception {
        UsuarioId usuarioId = unaPersonaCon(PerfilDeAcceso.CONDUCTOR);
        IdentidadVO identidad = ConductorMadre.unaIdentidad();

        ResultActions respuesta = presentarIdentidad(usuarioId, identidad)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));

        assertThat(conductorDe(usuarioId).getIdentidad()).isEqualTo(identidad);
        Presentacion<IdentidadVO> presentada = conductorDe(usuarioId).getHistorialIdentidad().ultima().orElseThrow();
        assertThat(presentada.getId().valor()).isEqualTo(presentacionDe(respuesta));
        assertThat(contenidoGuardado(presentada.getArchivos().get(0))).isEqualTo(frente);
        assertThat(contenidoGuardado(presentada.getArchivos().get(1))).isEqualTo(dorso);
    }

    @Test
    void alCorregirlaBorraLasFotosAnteriores() throws Exception {
        UsuarioId usuarioId = unaPersonaCon(PerfilDeAcceso.CONDUCTOR);
        presentarIdentidad(usuarioId, ConductorMadre.unaIdentidad()).andExpect(status().isCreated());
        List<ArchivoDeDocumento> anteriores = conductorDe(usuarioId).getHistorialIdentidad().archivosPorReemplazar();
        IdentidadVO corregida = ConductorMadre.unaIdentidad();

        presentarIdentidad(usuarioId, corregida).andExpect(status().isCreated());

        assertThat(conductorDe(usuarioId).getIdentidad()).isEqualTo(corregida);
        assertThat(anteriores).hasSize(2).noneMatch(this::estaGuardado);
    }

    @Test
    void elDniDeOtroConductorRespondeConflicto() throws Exception {
        IdentidadVO identidad = ConductorMadre.unaIdentidad();
        presentarIdentidad(unaPersonaCon(PerfilDeAcceso.CONDUCTOR), identidad).andExpect(status().isCreated());

        presentarIdentidad(unaPersonaCon(PerfilDeAcceso.CONDUCTOR), identidad)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("DNI_DE_CONDUCTOR_YA_REGISTRADO"));
    }

    @Test
    void unClienteNoPuedePresentarDocumentosDeConductor() throws Exception {
        UsuarioId cliente = unaPersonaCon(PerfilDeAcceso.CLIENTE);

        presentarIdentidad(cliente, ConductorMadre.unaIdentidad())
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("ACCESO_DENEGADO"));
        assertThat(conductorRepositorio.existeParaUsuario(cliente)).isFalse();
    }

    @Test
    void siFaltaUnaFotoRespondeSolicitudInvalida() throws Exception {
        IdentidadVO identidad = ConductorMadre.unaIdentidad();

        presentar(unaPersonaCon(PerfilDeAcceso.CONDUCTOR), multipart(PresentarIdentidadController.RUTA)
                .file(archivo("frente", frente))
                .param("dni", identidad.getDni().getValor()).param("cuil", identidad.getCuil().getValor()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));
    }
}
