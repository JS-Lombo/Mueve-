package com.mueve.app.conductor.conductor.command.shared.infrastructure.web;

import com.mueve.app.conductor.shared.domain.revision.EstadoDeRevision;
import com.mueve.app.conductor.shared.domain.revision.PresentacionId;

import java.util.UUID;

/**
 * Respuesta al presentar un documento: su identificador y que queda esperando la revisión.
 */
public record DocumentoPresentado(UUID presentacionId, EstadoDeRevision estado) {

    public static DocumentoPresentado pendiente(PresentacionId presentacionId) {
        return new DocumentoPresentado(presentacionId.valor(), EstadoDeRevision.PENDIENTE);
    }
}
