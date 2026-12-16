package com.mueve.app.autenticacion.usuario.command.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.escritura.EntidadEscrituraBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Entidad JPA (lado de escritura) de una persona usuaria de Mueve.
 *
 * <p>Solo representa la fila de la tabla {@code autenticacion.usuario}; el comportamiento pertenece
 * al modelo de dominio {@code Usuario}, que se traduce a/desde esta entidad con {@link UsuarioMapper}.
 */
@Getter
@Entity
@Table(name = "usuario", schema = "autenticacion")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UsuarioEntity extends EntidadEscrituraBase {

    @Column(name = "nombre", nullable = false, length = 50)
    private String nombre;

    @Column(name = "apellido", nullable = false, length = 50)
    private String apellido;

    @Column(name = "tipo_documento", nullable = false, length = 30)
    private String tipoDocumento;

    @Column(name = "numero_documento", nullable = false, length = 20)
    private String numeroDocumento;

    @Column(name = "correo_electronico", nullable = false, length = 254)
    private String correoElectronico;

    @Column(name = "telefono", nullable = false, length = 16)
    private String telefono;

    @Column(name = "fecha_nacimiento", nullable = false)
    private LocalDate fechaNacimiento;

    /** Identificador ({@code sub}) de la cuenta de Google; nulo si no se registró con Google. */
    @Column(name = "cuenta_google", unique = true, updatable = false, length = 255)
    private String cuentaGoogle;

    @SuppressWarnings("java:S107") // una fila con muchas columnas: la construye solo el mapper
    UsuarioEntity(UUID id, Long version, String nombre, String apellido, String tipoDocumento,
                  String numeroDocumento, String correoElectronico, String telefono,
                  LocalDate fechaNacimiento, String cuentaGoogle) {
        super(id, version);
        this.nombre = nombre;
        this.apellido = apellido;
        this.tipoDocumento = tipoDocumento;
        this.numeroDocumento = numeroDocumento;
        this.correoElectronico = correoElectronico;
        this.telefono = telefono;
        this.fechaNacimiento = fechaNacimiento;
        this.cuentaGoogle = cuentaGoogle;
    }
}
