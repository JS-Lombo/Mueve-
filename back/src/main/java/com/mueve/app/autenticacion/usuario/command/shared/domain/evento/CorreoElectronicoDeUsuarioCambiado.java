package com.mueve.app.autenticacion.usuario.command.shared.domain.evento;

import com.mueve.app.shared.domain.evento.EventoDeDominio;

import java.time.Instant;
import java.util.UUID;

/**
 * La persona usuaria cambió su correo electrónico.
 */
public record CorreoElectronicoDeUsuarioCambiado(
        UUID usuarioId, String correoAnterior, String correoNuevo, Instant ocurridoEn)
        implements EventoDeDominio {
}
