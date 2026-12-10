package com.mueve.app.autenticacion.usuario.query.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.lectura.EntidadLecturaBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

/**
 * Modelo de lectura (lado de consultas) de un usuario que se autentica en Mueve: tabla {@code autenticacion.vista_usuario}
 * de la base de datos de LECTURA. Inmutable para la aplicación.
 */
@Getter
@Entity
@Immutable
@Table(name = "vista_usuario", schema = "autenticacion")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VistaUsuarioEntity extends EntidadLecturaBase {

    @Column(name = "nombre", nullable = false, length = 50)
    private String nombre;
}
