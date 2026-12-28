package com.mueve.app.conductor.conductor.command.shared.infrastructure.persistence;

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
 * Entidad JPA (lado de escritura) de un conductor: fila de {@code conductor.conductor} y sus documentos
 * presentados, con la referencia a sus archivos. El comportamiento pertenece al modelo de dominio {@code Conductor}.
 *
 * <p>DNI, CUIL y número de licencia repiten los del documento que vale, para que la base garantice que dos
 * conductores no usen el mismo.
 */
@Getter
@Entity
@Table(name = "conductor", schema = "conductor")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ConductorEntity extends EntidadEscrituraBase {

    /** Referencia por identidad a {@code autenticacion.usuario}; única (relación uno a uno). */
    @Column(name = "usuario_id", nullable = false, unique = true, updatable = false)
    private UUID usuarioId;

    @Column(name = "dni", nullable = false, unique = true, length = 8)
    private String dni;

    @Column(name = "cuil", nullable = false, unique = true, length = 11)
    private String cuil;

    /** Vacío hasta que presenta la licencia. */
    @Column(name = "numero_licencia", unique = true, length = 20)
    private String numeroLicencia;

    @Column(name = "estado", nullable = false, length = 30)
    private String estado;

    @Column(name = "motivo_suspension", length = 255)
    private String motivoSuspension;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "documento_conductor", schema = "conductor",
            joinColumns = @JoinColumn(name = "conductor_id"))
    private Set<DocumentoConductorEmbeddable> documentos = new HashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "archivo_conductor", schema = "conductor",
            joinColumns = @JoinColumn(name = "conductor_id"))
    private Set<ArchivoConductorEmbeddable> archivos = new HashSet<>();

    @SuppressWarnings("java:S107") // una fila con muchas columnas: la construye solo el mapper
    ConductorEntity(UUID id, Long version, UUID usuarioId, String dni, String cuil, String numeroLicencia,
                    String estado, String motivoSuspension, Set<DocumentoConductorEmbeddable> documentos,
                    Set<ArchivoConductorEmbeddable> archivos) {
        super(id, version);
        this.usuarioId = usuarioId;
        this.dni = dni;
        this.cuil = cuil;
        this.numeroLicencia = numeroLicencia;
        this.estado = estado;
        this.motivoSuspension = motivoSuspension;
        this.documentos = documentos;
        this.archivos = archivos;
    }
}
