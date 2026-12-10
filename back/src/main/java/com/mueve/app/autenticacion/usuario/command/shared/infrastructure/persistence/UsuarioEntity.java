package com.mueve.app.autenticacion.usuario.command.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.escritura.EntidadEscrituraBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Entidad JPA (lado de escritura) de un usuario que se autentica en Mueve.
 *
 * <p>Solo representa la fila de la tabla {@code autenticacion.usuario}; el comportamiento pertenece
 * al modelo de dominio {@code Usuario}, que se traduce a/desde esta entidad en el adaptador de persistencia.
 */
@Getter
@Entity
@Table(name = "usuario", schema = "autenticacion")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UsuarioEntity extends EntidadEscrituraBase {

    @Column(name = "nombre", nullable = false, length = 50)
    private String nombre;

    public UsuarioEntity(UUID id, String nombre) {
        super(id);
        this.nombre = nombre;
    }
}
