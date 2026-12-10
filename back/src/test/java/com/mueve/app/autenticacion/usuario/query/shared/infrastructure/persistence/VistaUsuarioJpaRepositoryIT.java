package com.mueve.app.autenticacion.usuario.query.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.lectura.PersistenciaLecturaConfig;
import com.mueve.app.soporte.PruebaIntegracion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Arrays;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class VistaUsuarioJpaRepositoryIT extends PruebaIntegracion {

    @Autowired
    private VistaUsuarioJpaRepository vistaUsuarioJpaRepository;

    @Autowired
    @Qualifier(PersistenciaLecturaConfig.DATA_SOURCE)
    private DataSource lecturaDataSource;

    @Test
    void debeConsultarUnaVistaDeUsuarioDesdeLaBaseDeLectura() {
        UUID id = UUID.randomUUID();
        new JdbcTemplate(lecturaDataSource).update(
                "INSERT INTO autenticacion.vista_usuario (id, nombre, actualizado_en) VALUES (?, ?, ?)",
                id, "Lucía", Timestamp.from(Instant.now()));

        VistaUsuarioEntity vista = vistaUsuarioJpaRepository.findById(id).orElseThrow();

        assertThat(vista.getNombre()).isEqualTo("Lucía");
        assertThat(vistaUsuarioJpaRepository.existsById(id)).isTrue();
    }

    @Test
    void elRepositorioDeLecturaNoExponeOperacionesDeEscritura() {
        assertThat(Arrays.stream(VistaUsuarioJpaRepository.class.getMethods()).map(java.lang.reflect.Method::getName))
                .noneMatch(nombre -> nombre.startsWith("save") || nombre.startsWith("delete"));
    }
}
