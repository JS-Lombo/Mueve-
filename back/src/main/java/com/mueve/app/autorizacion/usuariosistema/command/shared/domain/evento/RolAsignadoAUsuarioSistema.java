package com.mueve.app.autorizacion.usuariosistema.command.shared.domain.evento;

import com.mueve.app.shared.domain.evento.EventoDeDominio;

import java.time.Instant;
import java.util.UUID;

/**
 * Una cuenta recibió un rol (y con él, sus permisos).
 */
public record RolAsignadoAUsuarioSistema(UUID usuarioSistemaId, UUID rolId, Instant ocurridoEn)
        implements EventoDeDominio {
}
