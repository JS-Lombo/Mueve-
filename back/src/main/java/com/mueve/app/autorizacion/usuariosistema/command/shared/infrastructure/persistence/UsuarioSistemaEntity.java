package com.mueve.app.autorizacion.usuariosistema.command.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.escritura.EntidadEscrituraBase;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Entidad JPA (lado de escritura) de la cuenta de un usuario dentro de la aplicación.
 *
 * <p>Solo representa la fila de la tabla {@code autorizacion.usuario_sistema}, sus roles en
 * {@code autorizacion.usuario_sistema_rol} y sus excepciones de permiso en
 * {@code autorizacion.usuario_sistema_excepcion_permiso}; el comportamiento (máquina de estados, roles,
 * permisos) pertenece al modelo de dominio {@code UsuarioSistema}.
 */
@Getter
@Entity
@Table(name = "usuario_sistema", schema = "autorizacion")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UsuarioSistemaEntity extends EntidadEscrituraBase {

    /** Referencia por identidad a {@code autenticacion.usuario}; única (relación uno a uno). */
    @Column(name = "usuario_id", nullable = false, unique = true, updatable = false)
    private UUID usuarioId;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado;

    @Column(name = "motivo_bloqueo", length = 255)
    private String motivoBloqueo;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "usuario_sistema_rol", schema = "autorizacion",
            joinColumns = @JoinColumn(name = "usuario_sistema_id"))
    @Column(name = "rol_id", nullable = false)
    private Set<UUID> roles = new HashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "usuario_sistema_excepcion_permiso", schema = "autorizacion",
            joinColumns = @JoinColumn(name = "usuario_sistema_id"))
    private Set<ExcepcionDePermisoEmbeddable> excepcionesDePermiso = new HashSet<>();

    UsuarioSistemaEntity(UUID id, Long version, UUID usuarioId, String estado, String motivoBloqueo,
                         Set<UUID> roles, Set<ExcepcionDePermisoEmbeddable> excepcionesDePermiso) {
        super(id, version);
        this.usuarioId = usuarioId;
        this.estado = estado;
        this.motivoBloqueo = motivoBloqueo;
        this.roles = new HashSet<>(roles);
        this.excepcionesDePermiso = new HashSet<>(excepcionesDePermiso);
    }
}
