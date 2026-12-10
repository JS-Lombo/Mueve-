package com.mueve.app.envios.envio.query.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.lectura.EntidadLecturaBase;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

/**
 * Modelo de lectura (lado de consultas) de un envío de mercancía: tabla {@code envios.vista_envio}
 * de la base de datos de LECTURA. Inmutable para la aplicación.
 */
@Getter
@Entity
@Immutable
@Table(name = "vista_envio", schema = "envios")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VistaEnvioEntity extends EntidadLecturaBase {
}
