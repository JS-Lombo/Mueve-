package com.mueve.app.autorizacion.usuariosistema.command.shared.infrastructure.persistence;

import com.mueve.app.autorizacion.shared.domain.identificador.RolId;
import com.mueve.app.autorizacion.shared.domain.vo.MotivoBloqueoVO;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.EstadoUsuarioSistema;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistema;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistemaId;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * Traduce el modelo {@link UsuarioSistema} a/desde {@link UsuarioSistemaEntity}.
 */
@Component
class UsuarioSistemaMapper {

    UsuarioSistemaEntity aEntidad(UsuarioSistema usuarioSistema) {
        return new UsuarioSistemaEntity(
                usuarioSistema.getId().valor(),
                usuarioSistema.getVersion(),
                usuarioSistema.getUsuarioId().valor(),
                usuarioSistema.getEstado().name(),
                usuarioSistema.getMotivoBloqueo().map(MotivoBloqueoVO::getValor).orElse(null),
                usuarioSistema.getRoles().stream().map(RolId::valor).collect(Collectors.toSet()));
    }

    UsuarioSistema aModelo(UsuarioSistemaEntity entidad) {
        return UsuarioSistema.reconstituir(
                UsuarioSistemaId.of(entidad.getId()),
                entidad.getVersion(),
                UsuarioId.of(entidad.getUsuarioId()),
                EstadoUsuarioSistema.valueOf(entidad.getEstado()),
                entidad.getMotivoBloqueo() == null ? null : MotivoBloqueoVO.of(entidad.getMotivoBloqueo()),
                entidad.getRoles().stream().map(RolId::of).collect(Collectors.toSet()));
    }
}
