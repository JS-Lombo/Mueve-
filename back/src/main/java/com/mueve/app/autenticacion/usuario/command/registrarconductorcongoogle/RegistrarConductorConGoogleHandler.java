package com.mueve.app.autenticacion.usuario.command.registrarconductorcongoogle;

import com.mueve.app.autenticacion.shared.domain.exception.CuentaSinAccesoException;
import com.mueve.app.autenticacion.shared.domain.google.IdentidadGoogle;
import com.mueve.app.autenticacion.shared.domain.google.VerificadorDeCuentaGoogle;
import com.mueve.app.autenticacion.usuario.command.shared.domain.Usuario;
import com.mueve.app.autenticacion.usuario.command.shared.domain.UsuarioRepositorio;
import com.mueve.app.autenticacion.usuario.command.shared.registro.DatosDePersona;
import com.mueve.app.autenticacion.usuario.command.shared.registro.RegistroDePersonaConGoogle;
import com.mueve.app.shared.domain.acceso.ConsultaDeAcceso;
import com.mueve.app.shared.domain.acceso.PerfilDeAcceso;
import com.mueve.app.shared.domain.evento.PersonaRegistrada;
import com.mueve.app.shared.domain.evento.PublicadorDeEventos;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.shared.infrastructure.persistence.escritura.TransaccionEscritura;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.Optional;

/**
 * Caso de uso: registrar un conductor con su cuenta de Google.
 *
 * <ul>
 *   <li>Persona nueva: se registra con el perfil {@link PerfilDeAcceso#CONDUCTOR}
 *       (ver {@link RegistroDePersonaConGoogle}).</li>
 *   <li>Persona ya registrada (un cliente que quiere conducir): conserva sus datos y su rol anterior, y se le
 *       agrega el de conductor. Repetir el registro no cambia nada.</li>
 * </ul>
 *
 * <p>Tener el rol le permite entrar a la app, no trabajar: para eso tiene que presentar su documentación y ser
 * habilitado en el bounded context {@code conductor}.
 */
@Service
public class RegistrarConductorConGoogleHandler {

    private final VerificadorDeCuentaGoogle verificadorDeCuentaGoogle;
    private final UsuarioRepositorio usuarioRepositorio;
    private final ConsultaDeAcceso consultaDeAcceso;
    private final RegistroDePersonaConGoogle registroDePersonaConGoogle;
    private final PublicadorDeEventos publicadorDeEventos;
    private final Clock reloj;

    public RegistrarConductorConGoogleHandler(VerificadorDeCuentaGoogle verificadorDeCuentaGoogle,
                                              UsuarioRepositorio usuarioRepositorio, ConsultaDeAcceso consultaDeAcceso,
                                              RegistroDePersonaConGoogle registroDePersonaConGoogle,
                                              PublicadorDeEventos publicadorDeEventos, Clock reloj) {
        this.verificadorDeCuentaGoogle = verificadorDeCuentaGoogle;
        this.usuarioRepositorio = usuarioRepositorio;
        this.consultaDeAcceso = consultaDeAcceso;
        this.registroDePersonaConGoogle = registroDePersonaConGoogle;
        this.publicadorDeEventos = publicadorDeEventos;
        this.reloj = reloj;
    }

    /**
     * @throws CuentaSinAccesoException si la persona ya estaba registrada y su cuenta está desactivada o bloqueada
     */
    @TransaccionEscritura
    public UsuarioId registrarConductorConGoogle(RegistrarConductorConGoogleCommand command) {
        IdentidadGoogle cuentaGoogle = verificadorDeCuentaGoogle.verificar(command.tokenGoogle());
        Optional<Usuario> yaRegistrada = usuarioRepositorio.buscarPorCuentaGoogle(cuentaGoogle.identificador());
        if (yaRegistrada.isPresent()) {
            return agregarPerfilDeConductor(yaRegistrada.get().getId());
        }
        DatosDePersona datos = new DatosDePersona(command.nombre(), command.apellido(), command.tipoDocumento(),
                command.numeroDocumento(), command.telefono(), command.fechaNacimiento());
        return registroDePersonaConGoogle.registrar(cuentaGoogle, datos, PerfilDeAcceso.CONDUCTOR);
    }

    private UsuarioId agregarPerfilDeConductor(UsuarioId usuarioId) {
        boolean cuentaSinAcceso = consultaDeAcceso.accesoDe(usuarioId)
                .filter(acceso -> !acceso.puedeOperar())
                .isPresent();
        if (cuentaSinAcceso) {
            throw new CuentaSinAccesoException();
        }
        publicadorDeEventos.publicar(new PersonaRegistrada(usuarioId, PerfilDeAcceso.CONDUCTOR, reloj.instant()));
        return usuarioId;
    }
}
