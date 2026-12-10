package com.mueve.app.conductor.conductor.command.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.escritura.EntidadEscrituraBase;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Entidad JPA (lado de escritura) de un conductor que realiza envíos.
 *
 * <p>Solo representa la fila de la tabla {@code conductor.conductor}; el comportamiento pertenece
 * al modelo de dominio {@code Conductor}, que se traduce a/desde esta entidad en el adaptador de persistencia.
 */
@Getter
@Entity
@Table(name = "conductor", schema = "conductor")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ConductorEntity extends EntidadEscrituraBase {

    public ConductorEntity(UUID id) {
        super(id);
    }
}
