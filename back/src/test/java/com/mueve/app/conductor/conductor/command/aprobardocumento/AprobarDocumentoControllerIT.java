package com.mueve.app.conductor.conductor.command.aprobardocumento;

import com.mueve.app.conductor.conductor.command.shared.PruebaDeDocumentos;
import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorMadre;
import com.mueve.app.conductor.shared.domain.revision.EstadoDeRevision;
import com.mueve.app.conductor.shared.domain.revision.Presentacion;
import com.mueve.app.conductor.shared.domain.revision.Revisor;
import com.mueve.app.conductor.shared.domain.vo.IdentidadVO;
import com.mueve.app.shared.domain.acceso.PerfilDeAcceso;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AprobarDocumentoControllerIT extends PruebaDeDocumentos {

    private Conductor unConductorConIdentidadPendiente() {
        Conductor conductor = ConductorMadre.unConductorRecienRegistrado(unaPersonaCon(PerfilDeAcceso.CONDUCTOR));
        conductorRepositorio.guardar(conductor);
        return conductor;
    }

    private ResultActions aprobar(UsuarioId revisor, UUID conductorId, String tipo, UUID presentacionId)
            throws Exception {
        return enviarComo(revisor, post(AprobarDocumentoController.RUTA, conductorId, tipo, presentacionId));
    }

    private static UUID identidadDe(Conductor conductor) {
        return conductor.getHistorialIdentidad().ultima().orElseThrow().getId().valor();
    }

    @Test
    void unRevisorApruebaElDocumento() throws Exception {
        Conductor conductor = unConductorConIdentidadPendiente();
        UsuarioId revisor = unRevisor();

        aprobar(revisor, conductor.getId().valor(), "IDENTIDAD", identidadDe(conductor))
                .andExpect(status().isNoContent());

        Presentacion<IdentidadVO> revisada =
                conductorDe(conductor.getUsuarioId()).getHistorialIdentidad().ultima().orElseThrow();
        assertThat(revisada.getEstado()).isEqualTo(EstadoDeRevision.APROBADO);
        assertThat(revisada.getRevisadoPor()).contains(Revisor.persona(revisor));
    }

    @Test
    void noSeApruebaDosVeces() throws Exception {
        Conductor conductor = unConductorConIdentidadPendiente();
        UsuarioId revisor = unRevisor();
        aprobar(revisor, conductor.getId().valor(), "IDENTIDAD", identidadDe(conductor));

        aprobar(revisor, conductor.getId().valor(), "IDENTIDAD", identidadDe(conductor))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("DOCUMENTO_SIN_REVISION_PENDIENTE"));
    }

    @Test
    void unConductorNoPuedeAprobarDocumentos() throws Exception {
        Conductor conductor = unConductorConIdentidadPendiente();

        aprobar(conductor.getUsuarioId(), conductor.getId().valor(), "IDENTIDAD", identidadDe(conductor))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("ACCESO_DENEGADO"));
        assertThat(conductorDe(conductor.getUsuarioId()).getHistorialIdentidad().estaPendiente()).isTrue();
    }

    @Test
    void unConductorOUnTipoInexistenteSeRechazan() throws Exception {
        UsuarioId revisor = unRevisor();

        aprobar(revisor, UUID.randomUUID(), "IDENTIDAD", UUID.randomUUID())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("CONDUCTOR_NO_ENCONTRADO"));
        aprobar(revisor, UUID.randomUUID(), "PASAPORTE", UUID.randomUUID())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));
    }
}
