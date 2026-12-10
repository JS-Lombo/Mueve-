package com.mueve.app.autenticacion.usuario.command.shared.infrastructure.persistence;

import com.mueve.app.autenticacion.usuario.command.shared.domain.Usuario;
import com.mueve.app.autenticacion.usuario.command.shared.domain.UsuarioMadre;
import com.mueve.app.shared.infrastructure.persistence.lectura.PersistenciaLecturaConfig;
import com.mueve.app.soporte.PruebaIntegracion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

import static org.assertj.core.api.Assertions.assertThat;

class UsuarioJpaRepositoryIT extends PruebaIntegracion {

    @Autowired
    private UsuarioJpaRepository usuarioJpaRepository;

    @Autowired
    private UsuarioMapper usuarioMapper;

    @Autowired
    @Qualifier(PersistenciaLecturaConfig.DATA_SOURCE)
    private DataSource lecturaDataSource;

    @Test
    void debeGuardarConAuditoriaEnLaBaseDeEscritura() {
        Usuario usuario = UsuarioMadre.unUsuarioNuevo();

        usuarioJpaRepository.saveAndFlush(usuarioMapper.aEntidad(usuario));

        UsuarioEntity guardado = usuarioJpaRepository.findById(usuario.getId().valor()).orElseThrow();
        assertThat(guardado.getVersion()).isZero();
        assertThat(guardado.getCreadoEn()).isNotNull();
        assertThat(guardado.getActualizadoEn()).isNotNull();
    }

    @Test
    void elUsuarioGuardadoNoSeEscribeEnLaBaseDeLectura() {
        Usuario usuario = UsuarioMadre.unUsuarioNuevo();

        usuarioJpaRepository.saveAndFlush(usuarioMapper.aEntidad(usuario));

        Integer filasEnLectura = new JdbcTemplate(lecturaDataSource).queryForObject(
                "SELECT COUNT(*) FROM autenticacion.vista_usuario WHERE id = ?", Integer.class, usuario.getId().valor());
        assertThat(filasEnLectura).isZero();
    }
}
