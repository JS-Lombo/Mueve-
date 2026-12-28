package com.mueve.app.conductor.conductor.command.presentarcertificadoantecedentes;

import com.mueve.app.conductor.conductor.command.shared.PruebaDePresentacion;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorMadre;
import com.mueve.app.conductor.shared.domain.archivo.ArchivoMadre;
import com.mueve.app.conductor.shared.domain.revision.Presentacion;
import com.mueve.app.conductor.shared.domain.vo.CertificadoAntecedentesVO;
import com.mueve.app.shared.domain.acceso.PerfilDeAcceso;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PresentarCertificadoAntecedentesControllerIT extends PruebaDePresentacion {

    private final LocalDate emision = LocalDate.now().minusDays(10);

    private ResultActions presentarCertificado(UsuarioId usuarioId, byte[] certificado) throws Exception {
        return presentar(usuarioId, multipart(PresentarCertificadoAntecedentesController.RUTA)
                .file(archivo("certificado", certificado))
                .param("numero", "RNR-123456").param("emision", emision.toString()));
    }

    private UsuarioId unConductorConIdentidad() {
        UsuarioId usuarioId = unaPersonaCon(PerfilDeAcceso.CONDUCTOR);
        conductorRepositorio.guardar(ConductorMadre.unConductorRecienRegistrado(usuarioId));
        return usuarioId;
    }

    @Test
    void debeGuardarElCertificadoYSuPdf() throws Exception {
        UsuarioId usuarioId = unConductorConIdentidad();
        byte[] pdf = ArchivoMadre.unPdf();

        ResultActions respuesta = presentarCertificado(usuarioId, pdf)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));

        Presentacion<CertificadoAntecedentesVO> presentada =
                conductorDe(usuarioId).getHistorialCertificadoAntecedentes().ultima().orElseThrow();
        assertThat(presentada.getId().valor()).isEqualTo(presentacionDe(respuesta));
        assertThat(presentada.getDocumento()).isEqualTo(CertificadoAntecedentesVO.of("RNR-123456", emision));
        assertThat(contenidoGuardado(presentada.getArchivos().getFirst())).isEqualTo(pdf);
    }

    @Test
    void unaFotoDelCertificadoSeRechaza() throws Exception {
        presentarCertificado(unConductorConIdentidad(), ArchivoMadre.unaFoto())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALOR_INVALIDO"))
                .andExpect(jsonPath("$.campo").value("certificado"));
    }

    @Test
    void sinIdentidadPresentadaRespondeNoRegistrado() throws Exception {
        presentarCertificado(unaPersonaCon(PerfilDeAcceso.CONDUCTOR), ArchivoMadre.unPdf())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("CONDUCTOR_NO_REGISTRADO"));
    }
}
