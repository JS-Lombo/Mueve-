package com.mueve.app.conductor.conductor.command.rechazardocumento;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorRepositorio;
import com.mueve.app.conductor.conductor.command.shared.domain.exception.ConductorNoEncontradoException;
import com.mueve.app.conductor.shared.domain.revision.MotivoDeRechazoVO;
import com.mueve.app.conductor.shared.domain.revision.PresentacionId;
import com.mueve.app.conductor.shared.domain.revision.Revisor;
import com.mueve.app.shared.domain.identificador.ConductorId;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.shared.infrastructure.persistence.escritura.TransaccionEscritura;
import org.springframework.stereotype.Service;

import java.time.Clock;

/**
 * Caso de uso: un revisor rechaza un documento del conductor, con el motivo. Si es grave, el conductor deja de poder
 * hacer envíos hasta que se le apruebe otro.
 */
@Service
public class RechazarDocumentoHandler {

    private final ConductorRepositorio conductorRepositorio;
    private final Clock reloj;

    public RechazarDocumentoHandler(ConductorRepositorio conductorRepositorio, Clock reloj) {
        this.conductorRepositorio = conductorRepositorio;
        this.reloj = reloj;
    }

    /**
     * @throws ConductorNoEncontradoException si no existe ese conductor
     */
    @TransaccionEscritura
    public void rechazarDocumento(RechazarDocumentoCommand command) {
        MotivoDeRechazoVO motivo = MotivoDeRechazoVO.of(command.causa(), command.detalle());
        Conductor conductor = conductorRepositorio.buscarPorId(ConductorId.of(command.conductorId()))
                .orElseThrow(ConductorNoEncontradoException::new);
        conductor.rechazarDocumento(command.tipo(), PresentacionId.of(command.presentacionId()),
                Revisor.persona(UsuarioId.of(command.revisorId())), motivo, reloj);
        conductorRepositorio.guardar(conductor);
    }
}
