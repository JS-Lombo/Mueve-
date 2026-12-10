package com.mueve.app.autorizacion.usuariosistema.query.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.lectura.EntidadLecturaBase;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

/**
 * Modelo de lectura (lado de consultas) de un usuario del sistema con roles y permisos: tabla {@code autorizacion.vista_usuario_sistema}
 * de la base de datos de LECTURA. Inmutable para la aplicación.
 */
@Getter
@Entity
@Immutable
@Table(name = "vista_usuario_sistema", schema = "autorizacion")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VistaUsuarioSistemaEntity extends EntidadLecturaBase {
}
