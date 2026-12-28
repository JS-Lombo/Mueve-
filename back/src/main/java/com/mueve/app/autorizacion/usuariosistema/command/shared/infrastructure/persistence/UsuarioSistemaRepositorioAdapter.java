package com.mueve.app.autorizacion.usuariosistema.command.shared.infrastructure.persistence;

import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistema;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistemaId;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistemaRepositorio;
import com.mueve.app.autorizacion.shared.infrastructure.acceso.CacheDeAccesos;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Adaptador de salida: implementa el puerto {@link UsuarioSistemaRepositorio} con Spring Data JPA.
 */
@Component
public class UsuarioSistemaRepositorioAdapter implements UsuarioSistemaRepositorio {

    private final UsuarioSistemaJpaRepository usuarioSistemaJpaRepository;
    private final UsuarioSistemaMapper usuarioSistemaMapper;
    private final CacheDeAccesos cacheDeAccesos;

    public UsuarioSistemaRepositorioAdapter(UsuarioSistemaJpaRepository usuarioSistemaJpaRepository,
                                            UsuarioSistemaMapper usuarioSistemaMapper, CacheDeAccesos cacheDeAccesos) {
        this.usuarioSistemaJpaRepository = usuarioSistemaJpaRepository;
        this.usuarioSistemaMapper = usuarioSistemaMapper;
        this.cacheDeAccesos = cacheDeAccesos;
    }

    @Override
    public void guardar(UsuarioSistema usuarioSistema) {
        usuarioSistemaJpaRepository.saveAndFlush(usuarioSistemaMapper.aEntidad(usuarioSistema));
        cacheDeAccesos.invalidar(usuarioSistema.getUsuarioId());
    }

    @Override
    public Optional<UsuarioSistema> buscarPorId(UsuarioSistemaId id) {
        return usuarioSistemaJpaRepository.findById(id.valor()).map(usuarioSistemaMapper::aModelo);
    }

    @Override
    public Optional<UsuarioSistema> buscarPorUsuarioId(UsuarioId usuarioId) {
        return usuarioSistemaJpaRepository.findByUsuarioId(usuarioId.valor()).map(usuarioSistemaMapper::aModelo);
    }

    @Override
    public boolean existeParaUsuario(UsuarioId usuarioId) {
        return usuarioSistemaJpaRepository.existsByUsuarioId(usuarioId.valor());
    }
}
