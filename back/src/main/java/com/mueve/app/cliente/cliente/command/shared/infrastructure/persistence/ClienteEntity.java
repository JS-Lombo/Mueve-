package com.mueve.app.cliente.cliente.command.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.escritura.EntidadEscrituraBase;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Entidad JPA (lado de escritura) de un cliente que solicita envíos.
 *
 * <p>Solo representa la fila de la tabla {@code cliente.cliente}; el comportamiento pertenece
 * al modelo de dominio {@code Cliente}, que se traduce a/desde esta entidad en el adaptador de persistencia.
 */
@Getter
@Entity
@Table(name = "cliente", schema = "cliente")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ClienteEntity extends EntidadEscrituraBase {

    public ClienteEntity(UUID id) {
        super(id);
    }
}
