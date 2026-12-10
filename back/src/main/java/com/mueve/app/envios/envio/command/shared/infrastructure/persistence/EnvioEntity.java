package com.mueve.app.envios.envio.command.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.escritura.EntidadEscrituraBase;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Entidad JPA (lado de escritura) de un envío de mercancía.
 *
 * <p>Solo representa la fila de la tabla {@code envios.envio}; el comportamiento pertenece
 * al modelo de dominio {@code Envio}, que se traduce a/desde esta entidad en el adaptador de persistencia.
 */
@Getter
@Entity
@Table(name = "envio", schema = "envios")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EnvioEntity extends EntidadEscrituraBase {

    public EnvioEntity(UUID id) {
        super(id);
    }
}
