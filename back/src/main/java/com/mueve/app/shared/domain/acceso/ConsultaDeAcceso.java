package com.mueve.app.shared.domain.acceso;

import com.mueve.app.shared.domain.identificador.UsuarioId;

import java.util.Optional;

/**
 * Puerto: consulta qué puede hacer una persona en la aplicación. Lo implementa {@code autorizacion}, dueño de
 * las cuentas, los roles y los permisos; así ningún otro bounded context depende de su modelo.
 */
public interface ConsultaDeAcceso {

    /** Vacío si la persona no tiene cuenta en la aplicación. */
    Optional<AccesoDeUsuario> accesoDe(UsuarioId usuarioId);
}
