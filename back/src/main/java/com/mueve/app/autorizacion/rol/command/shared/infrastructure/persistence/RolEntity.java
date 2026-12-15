package com.mueve.app.autorizacion.rol.command.shared.infrastructure.persistence;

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
 * Entidad JPA (lado de escritura) de un rol: tabla {@code autorizacion.rol} y sus permisos en
 * {@code autorizacion.rol_permiso}. El comportamiento pertenece al modelo de dominio {@code Rol}.
 */
@Getter
@Entity
@Table(name = "rol", schema = "autorizacion")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RolEntity extends EntidadEscrituraBase {

    @Column(name = "nombre", nullable = false, unique = true, updatable = false, length = 50)
    private String nombre;

    @Column(name = "descripcion", nullable = false, length = 255)
    private String descripcion;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "rol_permiso", schema = "autorizacion", joinColumns = @JoinColumn(name = "rol_id"))
    @Column(name = "permiso", nullable = false, length = 50)
    private Set<String> permisos = new HashSet<>();

    RolEntity(UUID id, Long version, String nombre, String descripcion, Set<String> permisos) {
        super(id, version);
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.permisos = new HashSet<>(permisos);
    }
}
