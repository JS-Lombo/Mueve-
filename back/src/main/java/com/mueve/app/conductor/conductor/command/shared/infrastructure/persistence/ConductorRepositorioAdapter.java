package com.mueve.app.conductor.conductor.command.shared.infrastructure.persistence;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorRepositorio;
import com.mueve.app.conductor.shared.domain.vo.CuilVO;
import com.mueve.app.conductor.shared.domain.vo.DniVO;
import com.mueve.app.shared.domain.evento.PublicadorDeEventos;
import com.mueve.app.shared.domain.identificador.ConductorId;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Adaptador de salida: implementa el puerto {@link ConductorRepositorio} con Spring Data JPA.
 */
@Component
public class ConductorRepositorioAdapter implements ConductorRepositorio {

    private final ConductorJpaRepository conductorJpaRepository;
    private final ConductorMapper conductorMapper;
    private final PublicadorDeEventos publicadorDeEventos;

    public ConductorRepositorioAdapter(ConductorJpaRepository conductorJpaRepository, ConductorMapper conductorMapper,
                                       PublicadorDeEventos publicadorDeEventos) {
        this.conductorJpaRepository = conductorJpaRepository;
        this.conductorMapper = conductorMapper;
        this.publicadorDeEventos = publicadorDeEventos;
    }

    @Override
    public void guardar(Conductor conductor) {
        conductorJpaRepository.saveAndFlush(conductorMapper.aEntidad(conductor));
        conductor.extraerEventos().forEach(publicadorDeEventos::publicar);
    }

    @Override
    public Optional<Conductor> buscarPorId(ConductorId id) {
        return conductorJpaRepository.findById(id.valor()).map(conductorMapper::aModelo);
    }

    @Override
    public Optional<Conductor> buscarPorUsuarioId(UsuarioId usuarioId) {
        return conductorJpaRepository.findByUsuarioId(usuarioId.valor()).map(conductorMapper::aModelo);
    }

    @Override
    public boolean existeParaUsuario(UsuarioId usuarioId) {
        return conductorJpaRepository.existsByUsuarioId(usuarioId.valor());
    }

    @Override
    public boolean existeConDni(DniVO dni) {
        return conductorJpaRepository.existsByDni(dni.getValor());
    }

    @Override
    public boolean existeConCuil(CuilVO cuil) {
        return conductorJpaRepository.existsByCuil(cuil.getValor());
    }

    @Override
    public boolean existeConNumeroDeLicencia(String numeroLicencia) {
        return conductorJpaRepository.existsByNumeroLicencia(numeroLicencia);
    }
}
