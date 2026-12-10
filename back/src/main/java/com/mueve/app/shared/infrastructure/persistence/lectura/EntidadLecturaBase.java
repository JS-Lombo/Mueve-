package com.mueve.app.shared.infrastructure.persistence.lectura;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Columnas comunes de toda vista (modelo de lectura) del lado de CONSULTAS.
 *
 * <p>Las vistas son de solo lectura para la aplicación: las alimentan proyecciones
 * a partir de los eventos del lado de escritura.
 */
@Getter
@MappedSuperclass
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class EntidadLecturaBase {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "actualizado_en", nullable = false)
    private Instant actualizadoEn;
}
