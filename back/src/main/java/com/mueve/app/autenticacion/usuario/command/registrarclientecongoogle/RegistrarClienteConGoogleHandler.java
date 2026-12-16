package com.mueve.app.autenticacion.usuario.command.registrarclientecongoogle;

import com.mueve.app.autenticacion.shared.domain.google.IdentidadGoogle;
import com.mueve.app.autenticacion.shared.domain.google.VerificadorDeCuentaGoogle;
import com.mueve.app.autenticacion.shared.domain.vo.ApellidoUsuarioVO;
import com.mueve.app.autenticacion.shared.domain.vo.DocumentoIdentidadVO;
import com.mueve.app.autenticacion.shared.domain.vo.FechaNacimientoVO;
import com.mueve.app.autenticacion.shared.domain.vo.NombreUsuarioVO;
import com.mueve.app.autenticacion.shared.domain.vo.TelefonoVO;
import com.mueve.app.autenticacion.usuario.command.shared.domain.Usuario;
import com.mueve.app.autenticacion.usuario.command.shared.domain.UsuarioRepositorio;
import com.mueve.app.autenticacion.usuario.command.shared.domain.exception.CorreoElectronicoYaRegistradoException;
import com.mueve.app.autenticacion.usuario.command.shared.domain.exception.CuentaGoogleYaRegistradaException;
import com.mueve.app.autenticacion.usuario.command.shared.domain.exception.DocumentoIdentidadYaRegistradoException;
import com.mueve.app.shared.domain.acceso.PerfilDeAcceso;
import com.mueve.app.shared.domain.evento.PersonaRegistrada;
import com.mueve.app.shared.domain.evento.PublicadorDeEventos;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.shared.infrastructure.persistence.escritura.TransaccionEscritura;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;

/**
 * Caso de uso: registrar un cliente con su cuenta de Google.
 *
 * <ol>
 *   <li>Verifica el token con Google.</li>
 *   <li>Rechaza la cuenta de Google, el correo o el documento si ya están registrados.</li>
 *   <li>Registra a la persona ({@link Usuario}), que debe tener la edad mínima.</li>
 *   <li>Publica {@link PersonaRegistrada} con el perfil {@link PerfilDeAcceso#CLIENTE}: {@code autorizacion}
 *       le crea la cuenta con el rol CLIENTE en la misma transacción.</li>
 * </ol>
 *
 * <p>El perfil lo fija este caso de uso: la app no puede elegir su rol.
 */
@Service
public class RegistrarClienteConGoogleHandler {

    private final VerificadorDeCuentaGoogle verificadorDeCuentaGoogle;
    private final UsuarioRepositorio usuarioRepositorio;
    private final PublicadorDeEventos publicadorDeEventos;
    private final Clock reloj;

    public RegistrarClienteConGoogleHandler(VerificadorDeCuentaGoogle verificadorDeCuentaGoogle,
                                            UsuarioRepositorio usuarioRepositorio,
                                            PublicadorDeEventos publicadorDeEventos, Clock reloj) {
        this.verificadorDeCuentaGoogle = verificadorDeCuentaGoogle;
        this.usuarioRepositorio = usuarioRepositorio;
        this.publicadorDeEventos = publicadorDeEventos;
        this.reloj = reloj;
    }

    @TransaccionEscritura
    public UsuarioId registrarClienteConGoogle(RegistrarClienteConGoogleCommand command) {
        IdentidadGoogle cuentaGoogle = verificadorDeCuentaGoogle.verificar(command.tokenGoogle());
        if (usuarioRepositorio.existeConCuentaGoogle(cuentaGoogle.identificador())) {
            throw new CuentaGoogleYaRegistradaException();
        }
        if (usuarioRepositorio.existeConCorreoElectronico(cuentaGoogle.correoElectronico())) {
            throw new CorreoElectronicoYaRegistradoException(cuentaGoogle.correoElectronico());
        }
        DocumentoIdentidadVO documentoIdentidad = DocumentoIdentidadVO.of(command.tipoDocumento(), command.numeroDocumento());
        if (usuarioRepositorio.existeConDocumentoIdentidad(documentoIdentidad)) {
            throw new DocumentoIdentidadYaRegistradoException();
        }

        Usuario clienteRegistrado = Usuario.registrarConGoogle(
                UsuarioId.nuevo(),
                cuentaGoogle.identificador(),
                NombreUsuarioVO.of(elegido(command.nombre(), cuentaGoogle.nombre())),
                ApellidoUsuarioVO.of(elegido(command.apellido(), cuentaGoogle.apellido())),
                documentoIdentidad,
                cuentaGoogle.correoElectronico(),
                TelefonoVO.of(command.telefono()),
                FechaNacimientoVO.of(command.fechaNacimiento(), reloj),
                LocalDate.now(reloj));
        usuarioRepositorio.guardar(clienteRegistrado);

        publicadorDeEventos.publicar(
                new PersonaRegistrada(clienteRegistrado.getId(), PerfilDeAcceso.CLIENTE, reloj.instant()));
        return clienteRegistrado.getId();
    }

    /** El dato que escribió la persona en la app tiene prioridad sobre el de Google. */
    private static String elegido(String delFormulario, String deGoogle) {
        return delFormulario != null && !delFormulario.isBlank() ? delFormulario : deGoogle;
    }
}
