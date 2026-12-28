package com.mueve.app.autenticacion.usuario.command.shared.registro;

import com.mueve.app.autenticacion.shared.domain.google.IdentidadGoogle;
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
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;

/**
 * Lo que comparten los registros con Google de las dos apps, una vez verificada la cuenta de Google:
 *
 * <ol>
 *   <li>Rechaza la cuenta de Google, el correo o el documento si ya están registrados.</li>
 *   <li>Registra a la persona ({@link Usuario}), que debe tener la edad mínima.</li>
 *   <li>Publica {@link PersonaRegistrada} con el perfil indicado: {@code autorizacion} le crea la cuenta con
 *       ese rol en la misma transacción.</li>
 * </ol>
 *
 * <p>El perfil lo fija el caso de uso que lo llama, nunca la app. La transacción también es la del caso de uso.
 */
@Component
public class RegistroDePersonaConGoogle {

    private final UsuarioRepositorio usuarioRepositorio;
    private final PublicadorDeEventos publicadorDeEventos;
    private final Clock reloj;

    public RegistroDePersonaConGoogle(UsuarioRepositorio usuarioRepositorio, PublicadorDeEventos publicadorDeEventos,
                                      Clock reloj) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.publicadorDeEventos = publicadorDeEventos;
        this.reloj = reloj;
    }

    public UsuarioId registrar(IdentidadGoogle cuentaGoogle, DatosDePersona datos, PerfilDeAcceso perfil) {
        if (usuarioRepositorio.existeConCuentaGoogle(cuentaGoogle.identificador())) {
            throw new CuentaGoogleYaRegistradaException();
        }
        if (usuarioRepositorio.existeConCorreoElectronico(cuentaGoogle.correoElectronico())) {
            throw new CorreoElectronicoYaRegistradoException(cuentaGoogle.correoElectronico());
        }
        DocumentoIdentidadVO documentoIdentidad = DocumentoIdentidadVO.of(datos.tipoDocumento(), datos.numeroDocumento());
        if (usuarioRepositorio.existeConDocumentoIdentidad(documentoIdentidad)) {
            throw new DocumentoIdentidadYaRegistradoException();
        }

        Usuario personaRegistrada = Usuario.registrarConGoogle(
                UsuarioId.nuevo(),
                cuentaGoogle.identificador(),
                NombreUsuarioVO.of(elegido(datos.nombre(), cuentaGoogle.nombre())),
                ApellidoUsuarioVO.of(elegido(datos.apellido(), cuentaGoogle.apellido())),
                documentoIdentidad,
                cuentaGoogle.correoElectronico(),
                TelefonoVO.of(datos.telefono()),
                FechaNacimientoVO.of(datos.fechaNacimiento(), reloj),
                LocalDate.now(reloj));
        usuarioRepositorio.guardar(personaRegistrada);

        publicadorDeEventos.publicar(new PersonaRegistrada(personaRegistrada.getId(), perfil, reloj.instant()));
        return personaRegistrada.getId();
    }

    /** El dato que escribió la persona en la app tiene prioridad sobre el de Google. */
    private static String elegido(String delFormulario, String deGoogle) {
        return delFormulario != null && !delFormulario.isBlank() ? delFormulario : deGoogle;
    }
}
