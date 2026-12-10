package com.mueve.app.autorizacion.usuariosistema.command.shared.domain.evento;

import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.EstadoUsuarioSistema;
import com.mueve.app.shared.domain.evento.EventoDeDominio;

import java.time.Instant;
import java.util.UUID;

/**
 * Cambió el estado de la cuenta de un usuario (desactivación, reactivación, bloqueo o desbloqueo).
 *
 * @param motivo motivo del bloqueo; {@code null} en cualquier otra transición
 */
public record EstadoDeUsuarioSistemaCambiado(
        UUID usuarioSistemaId,
        UUID usuarioId,
        EstadoUsuarioSistema estadoAnterior,
        EstadoUsuarioSistema estadoNuevo,
        String motivo,
        Instant ocurridoEn) implements EventoDeDominio {
}
