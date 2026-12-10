package com.mueve.app.conductor.conductor.query.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.lectura.EntidadLecturaBase;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

/**
 * Modelo de lectura (lado de consultas) de un conductor que realiza envíos: tabla {@code conductor.vista_conductor}
 * de la base de datos de LECTURA. Inmutable para la aplicación.
 */
@Getter
@Entity
@Immutable
@Table(name = "vista_conductor", schema = "conductor")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VistaConductorEntity extends EntidadLecturaBase {
}
