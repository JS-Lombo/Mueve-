package com.mueve.app.conductor.conductor.command.aprobardocumento;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorRepositorio;
import com.mueve.app.conductor.conductor.command.shared.domain.exception.ConductorNoEncontradoException;
import com.mueve.app.conductor.shared.domain.revision.PresentacionId;
import com.mueve.app.conductor.shared.domain.revision.Revisor;
import com.mueve.app.shared.domain.identificador.ConductorId;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.shared.infrastructure.persistence.escritura.TransaccionEscritura;
import org.springframework.stereotype.Service;

import java.time.Clock;

/**
 * Caso de uso: un revisor aprueba un documento del conductor, después de comprobar que es real, está vigente y
 * corresponde a la persona.
 */
@Service
public class AprobarDocumentoHandler {

    private final ConductorRepositorio conductorRepositorio;
    private final Clock reloj;

    public AprobarDocumentoHandler(ConductorRepositorio conductorRepositorio, Clock reloj) {
        this.conductorRepositorio = conductorRepositorio;
        this.reloj = reloj;
    }

    /**
     * @throws ConductorNoEncontradoException si no existe ese conductor
     */
    @TransaccionEscritura
    public void aprobarDocumento(AprobarDocumentoCommand command) {
        Conductor conductor = conductorRepositorio.buscarPorId(ConductorId.of(command.conductorId()))
                .orElseThrow(ConductorNoEncontradoException::new);
        conductor.aprobarDocumento(command.tipo(), PresentacionId.of(command.presentacionId()),
                Revisor.persona(UsuarioId.of(command.revisorId())), reloj);
        conductorRepositorio.guardar(conductor);
    }
}
