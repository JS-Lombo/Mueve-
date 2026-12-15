package com.mueve.app.autorizacion.rol.command.shared.domain.evento;

import com.mueve.app.autorizacion.shared.domain.Permiso;
import com.mueve.app.shared.domain.evento.EventoDeDominio;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/**
 * Se creó un rol con sus permisos iniciales.
 */
public record RolCreado(UUID rolId, String nombre, Set<Permiso> permisos, Instant ocurridoEn)
        implements EventoDeDominio {
}
