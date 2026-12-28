package com.mueve.app.autenticacion.sesion.command.shared.infrastructure.persistence;

import com.mueve.app.autenticacion.sesion.command.shared.domain.Sesion;
import com.mueve.app.autenticacion.sesion.command.shared.domain.SesionId;
import com.mueve.app.autenticacion.sesion.command.shared.domain.SesionRepositorio;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Adaptador de salida: implementa el puerto {@link SesionRepositorio} con Spring Data JPA.
 */
@Component
public class SesionRepositorioAdapter implements SesionRepositorio {

    private final SesionJpaRepository sesionJpaRepository;
    private final SesionMapper sesionMapper;

    public SesionRepositorioAdapter(SesionJpaRepository sesionJpaRepository, SesionMapper sesionMapper) {
        this.sesionJpaRepository = sesionJpaRepository;
        this.sesionMapper = sesionMapper;
    }

    @Override
    public void guardar(Sesion sesion) {
        sesionJpaRepository.saveAndFlush(sesionMapper.aEntidad(sesion));
    }

    @Override
    public Optional<Sesion> buscarPorId(SesionId id) {
        return sesionJpaRepository.findById(id.valor()).map(sesionMapper::aModelo);
    }
}
