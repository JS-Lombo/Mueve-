package com.mueve.app.conductor.conductor.command.verificardocumento;

import com.mueve.app.conductor.conductor.command.shared.domain.TipoDocumentoConductor;

import java.util.UUID;

/**
 * Comprobar de forma automática un documento recién presentado.
 */
public record VerificarDocumentoCommand(UUID conductorId, TipoDocumentoConductor tipo, UUID presentacionId) {
}
