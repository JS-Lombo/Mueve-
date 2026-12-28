package com.mueve.app.shared.domain.acceso;

import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.shared.domain.vo.Valores;

import java.util.Set;

/**
 * Lo que una persona puede hacer en la aplicación en este momento: si su cuenta puede operar (no está
 * desactivada ni bloqueada) y sus permisos efectivos, por nombre.
 *
 * <p>Vive en el shared kernel porque lo calcula {@code autorizacion} y lo usan {@code autenticacion} (para no
 * abrir sesión a una cuenta bloqueada) y la seguridad HTTP (para autorizar cada request).
 */
public record AccesoDeUsuario(UsuarioId usuarioId, boolean puedeOperar, Set<String> permisos) {

    public AccesoDeUsuario {
        Valores.requerido("usuarioId", usuarioId);
        permisos = Set.copyOf(Valores.requerido("permisos", permisos));
    }

    /** Tiene el permiso y su cuenta puede operar. */
    public boolean puede(String permiso) {
        return puedeOperar && permisos.contains(permiso);
    }
}
