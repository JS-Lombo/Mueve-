package com.mueve.app.conductor.conductor.command.presentarlicencia;

import com.mueve.app.conductor.conductor.command.shared.PruebaDePresentacion;
import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorMadre;
import com.mueve.app.conductor.shared.domain.archivo.ArchivoMadre;
import com.mueve.app.conductor.shared.domain.revision.Presentacion;
import com.mueve.app.conductor.shared.domain.vo.LicenciaConducirVO;
import com.mueve.app.shared.domain.acceso.PerfilDeAcceso;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;
import java.util.Set;

import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.A_1_2;
import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.B_1;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PresentarLicenciaControllerIT extends PruebaDePresentacion {

    private final byte[] frente = ArchivoMadre.unaFoto();

    private ResultActions presentarLicencia(UsuarioId usuarioId, String numero, String clases, String vencimiento)
            throws Exception {
        return presentar(usuarioId, multipart(PresentarLicenciaController.RUTA)
                .file(archivo("frente", frente)).file(archivo("dorso", ArchivoMadre.unaFoto()))
                .param("numero", numero).param("clases", clases).param("vencimiento", vencimiento));
    }

    private UsuarioId unConductorConIdentidad() {
        UsuarioId usuarioId = unaPersonaCon(PerfilDeAcceso.CONDUCTOR);
        conductorRepositorio.guardar(ConductorMadre.unConductorRecienRegistrado(usuarioId));
        return usuarioId;
    }

    @Test
    void debeGuardarLaLicenciaYSusFotos() throws Exception {
        UsuarioId usuarioId = unConductorConIdentidad();
        String numero = ConductorMadre.unaLicencia(B_1).getNumero();

        ResultActions respuesta = presentarLicencia(usuarioId, numero, "B_1,A_1_2", "2035-05-20")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));

        Presentacion<LicenciaConducirVO> presentada =
                conductorDe(usuarioId).getHistorialLicencia().ultima().orElseThrow();
        assertThat(presentada.getId().valor()).isEqualTo(presentacionDe(respuesta));
        assertThat(presentada.getDocumento())
                .isEqualTo(LicenciaConducirVO.of(numero, Set.of(B_1, A_1_2), LocalDate.of(2035, 5, 20)));
        assertThat(contenidoGuardado(presentada.getArchivos().getFirst())).isEqualTo(frente);
    }

    @Test
    void sinIdentidadPresentadaRespondeNoRegistrado() throws Exception {
        presentarLicencia(unaPersonaCon(PerfilDeAcceso.CONDUCTOR), "1020304050", "B_1", "2035-05-20")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("CONDUCTOR_NO_REGISTRADO"));
    }

    @Test
    void laLicenciaDeOtroConductorRespondeConflicto() throws Exception {
        Conductor otro = ConductorMadre.unConductorPendiente(B_1);
        conductorRepositorio.guardar(otro);

        presentarLicencia(unConductorConIdentidad(), otro.getLicencia().orElseThrow().getNumero(), "B_1", "2035-05-20")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("LICENCIA_YA_REGISTRADA"));
    }

    @Test
    void unaLicenciaVencidaOUnaClaseInexistenteSeRechazan() throws Exception {
        UsuarioId usuarioId = unConductorConIdentidad();

        presentarLicencia(usuarioId, "1020304050", "B_1", "2020-01-01")
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.codigo").value("DOCUMENTO_VENCIDO"));
        presentarLicencia(usuarioId, "1020304050", "Z_9", "2035-05-20")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));
    }
}
