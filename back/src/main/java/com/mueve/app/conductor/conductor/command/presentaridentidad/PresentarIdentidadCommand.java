package com.mueve.app.conductor.conductor.command.presentaridentidad;

import java.util.UUID;

/**
 * El conductor presenta su DNI y su CUIL.
 *
 * @param usuarioId quien está autenticado; nunca un dato que envíe la app
 * @param frente    foto o PDF del frente del DNI
 * @param dorso     foto o PDF del dorso del DNI
 */
public record PresentarIdentidadCommand(UUID usuarioId, String dni, String cuil, byte[] frente, byte[] dorso) {
}
