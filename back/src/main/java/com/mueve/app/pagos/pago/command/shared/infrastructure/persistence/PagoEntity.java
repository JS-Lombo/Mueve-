package com.mueve.app.pagos.pago.command.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.escritura.EntidadEscrituraBase;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Entidad JPA (lado de escritura) de un pago asociado a un envío.
 *
 * <p>Solo representa la fila de la tabla {@code pagos.pago}; el comportamiento pertenece
 * al modelo de dominio {@code Pago}, que se traduce a/desde esta entidad en el adaptador de persistencia.
 */
@Getter
@Entity
@Table(name = "pago", schema = "pagos")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PagoEntity extends EntidadEscrituraBase {

    public PagoEntity(UUID id) {
        super(id);
    }
}
