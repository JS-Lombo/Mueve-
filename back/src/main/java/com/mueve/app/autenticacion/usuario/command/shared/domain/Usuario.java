package com.mueve.app.autenticacion.usuario.command.shared.domain;

import com.mueve.app.autenticacion.shared.domain.vo.ApellidoUsuarioVO;
import com.mueve.app.autenticacion.shared.domain.vo.CorreoElectronicoVO;
import com.mueve.app.autenticacion.shared.domain.vo.DocumentoIdentidadVO;
import com.mueve.app.autenticacion.shared.domain.vo.FechaNacimientoVO;
import com.mueve.app.autenticacion.shared.domain.vo.NombreUsuarioVO;
import com.mueve.app.autenticacion.shared.domain.vo.TelefonoVO;
import com.mueve.app.autenticacion.usuario.command.shared.domain.evento.CorreoElectronicoDeUsuarioCambiado;
import com.mueve.app.autenticacion.usuario.command.shared.domain.evento.UsuarioRegistrado;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.shared.domain.modelo.RaizDeAgregado;

import java.time.Instant;
import java.time.LocalDate;

import static com.mueve.app.shared.domain.vo.Valores.requerido;

/**
 * Persona que usa Mueve, sin importar si luego actúa como cliente o como conductor.
 *
 * <p>Invariantes:
 * <ul>
 *   <li>Todos los datos personales son obligatorios y válidos (los garantizan sus Value Objects).</li>
 *   <li>El documento de identidad y la fecha de nacimiento no cambian una vez registrados.</li>
 * </ul>
 *
 * <p>Los roles (cliente, conductor) y el acceso a la aplicación se modelan en otros bounded contexts,
 * que referencian a esta persona solo por su {@link UsuarioId}.
 */
public final class Usuario extends RaizDeAgregado {

    private final UsuarioId id;
    private NombreUsuarioVO nombre;
    private ApellidoUsuarioVO apellido;
    private final DocumentoIdentidadVO documentoIdentidad;
    private CorreoElectronicoVO correoElectronico;
    private TelefonoVO telefono;
    private final FechaNacimientoVO fechaNacimiento;

    private Usuario(UsuarioId id, Long version, NombreUsuarioVO nombre, ApellidoUsuarioVO apellido,
                    DocumentoIdentidadVO documentoIdentidad, CorreoElectronicoVO correoElectronico,
                    TelefonoVO telefono, FechaNacimientoVO fechaNacimiento) {
        super(version);
        this.id = requerido("id", id);
        this.nombre = requerido("nombre", nombre);
        this.apellido = requerido("apellido", apellido);
        this.documentoIdentidad = requerido("documentoIdentidad", documentoIdentidad);
        this.correoElectronico = requerido("correoElectronico", correoElectronico);
        this.telefono = requerido("telefono", telefono);
        this.fechaNacimiento = requerido("fechaNacimiento", fechaNacimiento);
    }

    /**
     * Registra una persona nueva en Mueve.
     */
    public static Usuario registrar(UsuarioId id, NombreUsuarioVO nombre, ApellidoUsuarioVO apellido,
                                    DocumentoIdentidadVO documentoIdentidad, CorreoElectronicoVO correoElectronico,
                                    TelefonoVO telefono, FechaNacimientoVO fechaNacimiento) {
        Usuario usuario = new Usuario(id, null, nombre, apellido, documentoIdentidad,
                correoElectronico, telefono, fechaNacimiento);
        usuario.registrarEvento(new UsuarioRegistrado(id.valor(), correoElectronico.getValor(), Instant.now()));
        return usuario;
    }

    /**
     * Reconstruye un usuario ya existente (desde persistencia). No genera eventos.
     */
    public static Usuario reconstituir(UsuarioId id, Long version, NombreUsuarioVO nombre, ApellidoUsuarioVO apellido,
                                       DocumentoIdentidadVO documentoIdentidad, CorreoElectronicoVO correoElectronico,
                                       TelefonoVO telefono, FechaNacimientoVO fechaNacimiento) {
        return new Usuario(id, requerido("version", version), nombre, apellido, documentoIdentidad,
                correoElectronico, telefono, fechaNacimiento);
    }

    public void actualizarNombreCompleto(NombreUsuarioVO nuevoNombre, ApellidoUsuarioVO nuevoApellido) {
        this.nombre = requerido("nombre", nuevoNombre);
        this.apellido = requerido("apellido", nuevoApellido);
    }

    public void cambiarCorreoElectronico(CorreoElectronicoVO nuevoCorreo) {
        requerido("correoElectronico", nuevoCorreo);
        if (nuevoCorreo.equals(correoElectronico)) {
            return;
        }
        CorreoElectronicoVO anterior = correoElectronico;
        this.correoElectronico = nuevoCorreo;
        registrarEvento(new CorreoElectronicoDeUsuarioCambiado(
                id.valor(), anterior.getValor(), nuevoCorreo.getValor(), Instant.now()));
    }

    public void cambiarTelefono(TelefonoVO nuevoTelefono) {
        this.telefono = requerido("telefono", nuevoTelefono);
    }

    public String nombreCompleto() {
        return nombre.getValor() + " " + apellido.getValor();
    }

    public int edadEn(LocalDate fecha) {
        return fechaNacimiento.edadEn(fecha);
    }

    public UsuarioId getId() {
        return id;
    }

    public NombreUsuarioVO getNombre() {
        return nombre;
    }

    public ApellidoUsuarioVO getApellido() {
        return apellido;
    }

    public DocumentoIdentidadVO getDocumentoIdentidad() {
        return documentoIdentidad;
    }

    public CorreoElectronicoVO getCorreoElectronico() {
        return correoElectronico;
    }

    public TelefonoVO getTelefono() {
        return telefono;
    }

    public FechaNacimientoVO getFechaNacimiento() {
        return fechaNacimiento;
    }
}
