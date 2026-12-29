package com.mueve.app.conductor.conductor.command.rechazardocumento;

import com.mueve.app.conductor.conductor.command.shared.PruebaDeDocumentos;
import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorMadre;
import com.mueve.app.conductor.shared.domain.revision.CausaDeRechazo;
import com.mueve.app.conductor.shared.domain.revision.MotivoDeRechazoVO;
import com.mueve.app.shared.domain.acceso.PerfilDeAcceso;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RechazarDocumentoControllerIT extends PruebaDeDocumentos {

    private Conductor unConductorConIdentidadPendiente() {
        Conductor conductor = ConductorMadre.unConductorRecienRegistrado(unaPersonaCon(PerfilDeAcceso.CONDUCTOR));
        conductorRepositorio.guardar(conductor);
        return conductor;
    }

    private ResultActions rechazarIdentidad(UsuarioId revisor, Conductor conductor, String motivo) throws Exception {
        return enviarComo(revisor, post(RechazarDocumentoController.RUTA, conductor.getId().valor(), "IDENTIDAD",
                conductor.getHistorialIdentidad().ultima().orElseThrow().getId().valor())
                .contentType(MediaType.APPLICATION_JSON).content(motivo));
    }

    @Test
    void unRevisorRechazaElDocumentoConSuMotivo() throws Exception {
        Conductor conductor = unConductorConIdentidadPendiente();

        rechazarIdentidad(unRevisor(), conductor,
                "{\"causa\": \"DATOS_NO_COINCIDEN\", \"detalle\": \"El CUIL no es el de la foto\"}")
                .andExpect(status().isNoContent());

        assertThat(conductorDe(conductor.getUsuarioId()).getHistorialIdentidad().ultima().orElseThrow()
                .getMotivoDeRechazo()).contains(MotivoDeRechazoVO.of(CausaDeRechazo.DATOS_NO_COINCIDEN,
                "El CUIL no es el de la foto"));
    }

    @Test
    void unMotivoInvalidoSeRechaza() throws Exception {
        Conductor conductor = unConductorConIdentidadPendiente();
        UsuarioId revisor = unRevisor();

        rechazarIdentidad(revisor, conductor, "{\"causa\": \"NO_ME_GUSTA\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));
        rechazarIdentidad(revisor, conductor, "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campo").value("causaDeRechazo"));
        rechazarIdentidad(revisor, conductor, "{\"causa\": \"REGISTRA_ANTECEDENTES\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campo").value("causaDeRechazo"));
    }

    @Test
    void unConductorNoPuedeRechazarDocumentos() throws Exception {
        Conductor conductor = unConductorConIdentidadPendiente();

        rechazarIdentidad(conductor.getUsuarioId(), conductor, "{\"causa\": \"ILEGIBLE\"}")
                .andExpect(status().isForbidden());
    }
}
