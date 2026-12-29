package com.mueve.app.conductor.conductor.command.verificardocumento;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorRepositorio;
import com.mueve.app.conductor.conductor.command.shared.domain.TipoDocumentoConductor;
import com.mueve.app.conductor.conductor.command.shared.domain.exception.ConductorNoEncontradoException;
import com.mueve.app.conductor.conductor.command.shared.domain.verificacion.DocumentoPorVerificar;
import com.mueve.app.conductor.conductor.command.shared.domain.verificacion.ResultadoDeVerificacion;
import com.mueve.app.conductor.conductor.command.shared.domain.verificacion.VerificadorDeDocumentos;
import com.mueve.app.conductor.shared.domain.revision.PresentacionId;
import com.mueve.app.conductor.shared.domain.revision.Revisor;
import com.mueve.app.shared.domain.identificador.ConductorId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Caso de uso: comprobar un documento con su {@link VerificadorDeDocumentos}. Si es válido lo aprueba el sistema; en
 * cualquier otro caso (inválido, sin determinar, sin verificador o con la fuente caída) sigue pendiente y lo revisa una
 * persona.
 *
 * <p>No abre una transacción: la fuente externa puede tardar y no debe retener una conexión a la base.
 */
@Service
public class VerificarDocumentoHandler {

    private static final Logger LOG = LoggerFactory.getLogger(VerificarDocumentoHandler.class);

    private final ConductorRepositorio conductorRepositorio;
    private final Map<TipoDocumentoConductor, VerificadorDeDocumentos> verificadores =
            new EnumMap<>(TipoDocumentoConductor.class);
    private final Clock reloj;

    public VerificarDocumentoHandler(ConductorRepositorio conductorRepositorio,
                                     List<VerificadorDeDocumentos> verificadores, Clock reloj) {
        this.conductorRepositorio = conductorRepositorio;
        this.reloj = reloj;
        for (VerificadorDeDocumentos verificador : verificadores) {
            if (this.verificadores.put(verificador.documentoQueVerifica(), verificador) != null) {
                throw new IllegalStateException("Hay más de un verificador para "
                        + verificador.documentoQueVerifica());
            }
        }
    }

    /**
     * @throws ConductorNoEncontradoException si no existe ese conductor
     */
    public void verificarDocumento(VerificarDocumentoCommand command) {
        VerificadorDeDocumentos verificador = verificadores.get(command.tipo());
        if (verificador == null) {
            return;
        }
        PresentacionId presentacionId = PresentacionId.of(command.presentacionId());
        ResultadoDeVerificacion resultado = buscar(command).documentoPorVerificar(command.tipo(), presentacionId)
                .map(documento -> verificar(verificador, documento, presentacionId))
                .orElse(ResultadoDeVerificacion.NO_DETERMINADO);
        LOG.info("Verificación automática de la presentación {} con {}: {}", presentacionId, verificador.nombre(),
                resultado);
        if (resultado == ResultadoDeVerificacion.VALIDO) {
            // Se vuelve a cargar porque el conductor pudo cambiar mientras respondía la fuente.
            Conductor conductor = buscar(command);
            conductor.aprobarDocumento(command.tipo(), presentacionId, Revisor.sistema(verificador.nombre()), reloj);
            conductorRepositorio.guardar(conductor);
        }
    }

    private Conductor buscar(VerificarDocumentoCommand command) {
        return conductorRepositorio.buscarPorId(ConductorId.of(command.conductorId()))
                .orElseThrow(ConductorNoEncontradoException::new);
    }

    private static ResultadoDeVerificacion verificar(VerificadorDeDocumentos verificador,
                                                     DocumentoPorVerificar documento, PresentacionId presentacionId) {
        try {
            return verificador.verificar(documento);
        } catch (RuntimeException fuenteCaida) {
            LOG.warn("{} no pudo verificar la presentación {}", verificador.nombre(), presentacionId, fuenteCaida);
            return ResultadoDeVerificacion.NO_DETERMINADO;
        }
    }
}
