package com.mueve.app.conductor.conductor.command.verificardocumento;

import com.mueve.app.conductor.conductor.command.presentaridentidad.PresentarIdentidadController;
import com.mueve.app.conductor.conductor.command.shared.PruebaDeDocumentos;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorMadre;
import com.mueve.app.conductor.conductor.command.shared.domain.TipoDocumentoConductor;
import com.mueve.app.conductor.conductor.command.shared.domain.verificacion.DocumentoPorVerificar;
import com.mueve.app.conductor.conductor.command.shared.domain.verificacion.ResultadoDeVerificacion;
import com.mueve.app.conductor.conductor.command.shared.domain.verificacion.VerificadorDeDocumentos;
import com.mueve.app.conductor.shared.domain.archivo.ArchivoMadre;
import com.mueve.app.conductor.shared.domain.revision.Presentacion;
import com.mueve.app.conductor.shared.domain.revision.Revisor;
import com.mueve.app.conductor.shared.domain.vo.IdentidadVO;
import com.mueve.app.shared.domain.acceso.PerfilDeAcceso;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

import java.time.Duration;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Presenta un documento por HTTP y comprueba que se verifica en segundo plano con el adaptador registrado.
 */
@Import(VerificarDocumentoListenerIT.ConVerificadorDePrueba.class)
class VerificarDocumentoListenerIT extends PruebaDeDocumentos {

    private static final Duration ESPERA = Duration.ofSeconds(10);

    @Autowired
    private VerificadorDePrueba verificador;

    private UsuarioId presentarIdentidad(IdentidadVO identidad) throws Exception {
        UsuarioId usuarioId = unaPersonaCon(PerfilDeAcceso.CONDUCTOR);
        enviarComo(usuarioId, multipart(PresentarIdentidadController.RUTA)
                .file(archivo("frente", ArchivoMadre.unaFoto())).file(archivo("dorso", ArchivoMadre.unaFoto()))
                .param("dni", identidad.getDni().getValor()).param("cuil", identidad.getCuil().getValor()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));
        return usuarioId;
    }

    private Presentacion<IdentidadVO> identidadDe(UsuarioId usuarioId) {
        return conductorDe(usuarioId).getHistorialIdentidad().ultima().orElseThrow();
    }

    @Test
    void unDocumentoValidoLoApruebaElSistema() throws Exception {
        verificador.resultado = ResultadoDeVerificacion.VALIDO;

        UsuarioId usuarioId = presentarIdentidad(ConductorMadre.unaIdentidad());

        await().atMost(ESPERA).untilAsserted(() -> assertThat(identidadDe(usuarioId).getRevisadoPor())
                .contains(Revisor.sistema(VerificadorDePrueba.NOMBRE)));
    }

    @Test
    void unDocumentoInvalidoQuedaParaUnaPersona() throws Exception {
        verificador.resultado = ResultadoDeVerificacion.INVALIDO;
        IdentidadVO identidad = ConductorMadre.unaIdentidad();

        UsuarioId usuarioId = presentarIdentidad(identidad);

        await().atMost(ESPERA).until(() -> verificador.consultadas.contains(identidad));
        assertThat(conductorDe(usuarioId).getHistorialIdentidad().estaPendiente()).isTrue();
    }

    @TestConfiguration
    static class ConVerificadorDePrueba {

        @Bean
        VerificadorDePrueba verificadorDePrueba() {
            return new VerificadorDePrueba();
        }
    }

    static class VerificadorDePrueba implements VerificadorDeDocumentos {

        static final String NOMBRE = "PRUEBA";

        private final Queue<IdentidadVO> consultadas = new ConcurrentLinkedQueue<>();
        private volatile ResultadoDeVerificacion resultado = ResultadoDeVerificacion.NO_DETERMINADO;

        @Override
        public String nombre() {
            return NOMBRE;
        }

        @Override
        public TipoDocumentoConductor documentoQueVerifica() {
            return TipoDocumentoConductor.IDENTIDAD;
        }

        @Override
        public ResultadoDeVerificacion verificar(DocumentoPorVerificar documento) {
            consultadas.add(documento.identidad());
            return resultado;
        }
    }
}
