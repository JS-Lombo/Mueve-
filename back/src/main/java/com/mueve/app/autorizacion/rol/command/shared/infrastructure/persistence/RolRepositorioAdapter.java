package com.mueve.app.autorizacion.rol.command.shared.infrastructure.persistence;

import com.mueve.app.autorizacion.rol.command.shared.domain.Rol;
import com.mueve.app.autorizacion.rol.command.shared.domain.RolRepositorio;
import com.mueve.app.autorizacion.shared.domain.identificador.RolId;
import com.mueve.app.autorizacion.shared.domain.vo.NombreRolVO;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Adaptador de salida: implementa el puerto {@link RolRepositorio} con Spring Data JPA.
 */
@Component
public class RolRepositorioAdapter implements RolRepositorio {

    private final RolJpaRepository rolJpaRepository;
    private final RolMapper rolMapper;

    public RolRepositorioAdapter(RolJpaRepository rolJpaRepository, RolMapper rolMapper) {
        this.rolJpaRepository = rolJpaRepository;
        this.rolMapper = rolMapper;
    }

    @Override
    public void guardar(Rol rol) {
        rolJpaRepository.saveAndFlush(rolMapper.aEntidad(rol));
    }

    @Override
    public Optional<Rol> buscarPorId(RolId id) {
        return rolJpaRepository.findById(id.valor()).map(rolMapper::aModelo);
    }

    @Override
    public Optional<Rol> buscarPorNombre(NombreRolVO nombre) {
        return rolJpaRepository.findByNombre(nombre.getValor()).map(rolMapper::aModelo);
    }

    @Override
    public List<Rol> buscarPorIds(Collection<RolId> ids) {
        return rolJpaRepository.findAllById(ids.stream().map(RolId::valor).toList()).stream()
                .map(rolMapper::aModelo)
                .toList();
    }

    @Override
    public boolean existeConNombre(NombreRolVO nombre) {
        return rolJpaRepository.existsByNombre(nombre.getValor());
    }
}
