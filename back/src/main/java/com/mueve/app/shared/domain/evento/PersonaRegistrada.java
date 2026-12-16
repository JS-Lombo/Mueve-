package com.mueve.app.shared.domain.evento;

import com.mueve.app.shared.domain.acceso.PerfilDeAcceso;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.shared.domain.vo.Valores;

import java.time.Instant;

/**
 * Evento de integración: una persona se registró en Mueve con un perfil. Lo publica {@code autenticacion}
 * y lo escucha {@code autorizacion} para darle acceso, sin que un bounded context dependa del otro.
 */
public record PersonaRegistrada(UsuarioId usuarioId, PerfilDeAcceso perfil, Instant ocurridoEn)
        implements EventoDeDominio {

    public PersonaRegistrada {
        Valores.requerido("usuarioId", usuarioId);
        Valores.requerido("perfil", perfil);
        Valores.requerido("ocurridoEn", ocurridoEn);
    }
}
