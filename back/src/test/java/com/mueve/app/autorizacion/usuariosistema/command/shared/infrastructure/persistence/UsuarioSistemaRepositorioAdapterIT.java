package com.mueve.app.autorizacion.usuariosistema.command.shared.infrastructure.persistence;

import com.mueve.app.autorizacion.shared.domain.vo.MotivoBloqueoVO;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.EstadoUsuarioSistema;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistema;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistemaId;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistemaRepositorio;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.soporte.PruebaIntegracion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UsuarioSistemaRepositorioAdapterIT extends PruebaIntegracion {

    @Autowired
    private UsuarioSistemaRepositorio usuarioSistemaRepositorio;

    @Test
    void debeGuardarYBuscarPorIdYPorUsuario() {
        UsuarioId usuarioId = UsuarioId.nuevo();
        UsuarioSistema usuarioSistema = UsuarioSistema.crearPara(UsuarioSistemaId.nuevo(), usuarioId);

        usuarioSistemaRepositorio.guardar(usuarioSistema);

        UsuarioSistema porId = usuarioSistemaRepositorio.buscarPorId(usuarioSistema.getId()).orElseThrow();
        assertThat(porId.getUsuarioId()).isEqualTo(usuarioId);
        assertThat(porId.getEstado()).isEqualTo(EstadoUsuarioSistema.ACTIVO);
        assertThat(usuarioSistemaRepositorio.buscarPorUsuarioId(usuarioId)).isPresent();
        assertThat(usuarioSistemaRepositorio.existeParaUsuario(usuarioId)).isTrue();
        assertThat(usuarioSistemaRepositorio.existeParaUsuario(UsuarioId.nuevo())).isFalse();
    }

    @Test
    void debePersistirElBloqueoConSuMotivoYElDesbloqueo() {
        UsuarioSistema usuarioSistema = UsuarioSistema.crearPara(UsuarioSistemaId.nuevo(), UsuarioId.nuevo());
        usuarioSistemaRepositorio.guardar(usuarioSistema);

        UsuarioSistema cargado = usuarioSistemaRepositorio.buscarPorId(usuarioSistema.getId()).orElseThrow();
        cargado.bloquear(MotivoBloqueoVO.of("Incumplimiento de términos"));
        usuarioSistemaRepositorio.guardar(cargado);

        UsuarioSistema bloqueado = usuarioSistemaRepositorio.buscarPorId(usuarioSistema.getId()).orElseThrow();
        assertThat(bloqueado.getEstado()).isEqualTo(EstadoUsuarioSistema.BLOQUEADO);
        assertThat(bloqueado.getMotivoBloqueo()).contains(MotivoBloqueoVO.of("Incumplimiento de términos"));

        bloqueado.desbloquear();
        usuarioSistemaRepositorio.guardar(bloqueado);

        UsuarioSistema desbloqueado = usuarioSistemaRepositorio.buscarPorId(usuarioSistema.getId()).orElseThrow();
        assertThat(desbloqueado.getEstado()).isEqualTo(EstadoUsuarioSistema.ACTIVO);
        assertThat(desbloqueado.getMotivoBloqueo()).isEmpty();
        assertThat(desbloqueado.getVersion()).isEqualTo(2L);
    }

    @Test
    void unUsuarioNoPuedeTenerDosCuentasEnLaAplicacion() {
        UsuarioId usuarioId = UsuarioId.nuevo();
        usuarioSistemaRepositorio.guardar(UsuarioSistema.crearPara(UsuarioSistemaId.nuevo(), usuarioId));

        assertThatThrownBy(() -> usuarioSistemaRepositorio.guardar(UsuarioSistema.crearPara(UsuarioSistemaId.nuevo(), usuarioId)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
