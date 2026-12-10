package com.mueve.app.autenticacion.usuario.command.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.lectura.PersistenciaLecturaConfig;
import com.mueve.app.soporte.PruebaIntegracion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class UsuarioJpaRepositoryIT extends PruebaIntegracion {

    @Autowired
    private UsuarioJpaRepository usuarioJpaRepository;

    @Autowired
    @Qualifier(PersistenciaLecturaConfig.DATA_SOURCE)
    private DataSource lecturaDataSource;

    @Test
    void debeGuardarYRecuperarUnUsuarioEnLaBaseDeEscritura() {
        UUID id = UUID.randomUUID();

        usuarioJpaRepository.saveAndFlush(new UsuarioEntity(id, "Ana María"));

        UsuarioEntity guardado = usuarioJpaRepository.findById(id).orElseThrow();
        assertThat(guardado.getNombre()).isEqualTo("Ana María");
        assertThat(guardado.getVersion()).isZero();
        assertThat(guardado.getCreadoEn()).isNotNull();
        assertThat(guardado.getActualizadoEn()).isNotNull();
    }

    @Test
    void elUsuarioGuardadoNoSeEscribeEnLaBaseDeLectura() {
        UUID id = UUID.randomUUID();

        usuarioJpaRepository.saveAndFlush(new UsuarioEntity(id, "Carlos"));

        Integer filasEnLectura = new JdbcTemplate(lecturaDataSource).queryForObject(
                "SELECT COUNT(*) FROM autenticacion.vista_usuario WHERE id = ?", Integer.class, id);
        assertThat(filasEnLectura).isZero();
    }
}
