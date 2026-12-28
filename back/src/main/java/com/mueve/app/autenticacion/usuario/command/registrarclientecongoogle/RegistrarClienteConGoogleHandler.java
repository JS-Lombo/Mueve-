package com.mueve.app.autenticacion.usuario.command.registrarclientecongoogle;

import com.mueve.app.autenticacion.shared.domain.google.IdentidadGoogle;
import com.mueve.app.autenticacion.shared.domain.google.VerificadorDeCuentaGoogle;
import com.mueve.app.autenticacion.usuario.command.shared.registro.DatosDePersona;
import com.mueve.app.autenticacion.usuario.command.shared.registro.RegistroDePersonaConGoogle;
import com.mueve.app.shared.domain.acceso.PerfilDeAcceso;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.shared.infrastructure.persistence.escritura.TransaccionEscritura;
import org.springframework.stereotype.Service;

/**
 * Caso de uso: registrar un cliente con su cuenta de Google.
 *
 * <p>Verifica el token con Google y registra a la persona con el perfil {@link PerfilDeAcceso#CLIENTE}
 * (ver {@link RegistroDePersonaConGoogle}). El perfil lo fija este caso de uso: la app no puede elegir su rol.
 */
@Service
public class RegistrarClienteConGoogleHandler {

    private final VerificadorDeCuentaGoogle verificadorDeCuentaGoogle;
    private final RegistroDePersonaConGoogle registroDePersonaConGoogle;

    public RegistrarClienteConGoogleHandler(VerificadorDeCuentaGoogle verificadorDeCuentaGoogle,
                                            RegistroDePersonaConGoogle registroDePersonaConGoogle) {
        this.verificadorDeCuentaGoogle = verificadorDeCuentaGoogle;
        this.registroDePersonaConGoogle = registroDePersonaConGoogle;
    }

    @TransaccionEscritura
    public UsuarioId registrarClienteConGoogle(RegistrarClienteConGoogleCommand command) {
        IdentidadGoogle cuentaGoogle = verificadorDeCuentaGoogle.verificar(command.tokenGoogle());
        DatosDePersona datos = new DatosDePersona(command.nombre(), command.apellido(), command.tipoDocumento(),
                command.numeroDocumento(), command.telefono(), command.fechaNacimiento());
        return registroDePersonaConGoogle.registrar(cuentaGoogle, datos, PerfilDeAcceso.CLIENTE);
    }
}
