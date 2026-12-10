package com.mueve.app.shared.infrastructure.persistence.escritura;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Columnas comunes de toda entidad JPA del lado de escritura:
 * identificador asignado por el dominio, bloqueo optimista y auditoría temporal.
 *
 * <p>Es un detalle de infraestructura: el comportamiento vive en los modelos de dominio,
 * no en las entidades JPA.
 */
@Getter
@MappedSuperclass
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class EntidadEscrituraBase {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @CreationTimestamp
    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn;

    @UpdateTimestamp
    @Column(name = "actualizado_en", nullable = false)
    private Instant actualizadoEn;

    protected EntidadEscrituraBase(UUID id) {
        this(id, null);
    }

    /**
     * @param version {@code null} para una fila nueva; la versión cargada para actualizar una existente
     *                (Hibernate la usa para el bloqueo optimista).
     */
    protected EntidadEscrituraBase(UUID id, Long version) {
        this.id = Objects.requireNonNull(id, "id");
        this.version = version;
    }

    @Override
    public final boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (otro == null || getClass() != otro.getClass()) {
            return false;
        }
        return id != null && id.equals(((EntidadEscrituraBase) otro).id);
    }

    @Override
    public final int hashCode() {
        return getClass().hashCode();
    }
}
