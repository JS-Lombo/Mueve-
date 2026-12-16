package com.mueve.app.conductor.vehiculo.command.shared.infrastructure.persistence;

import com.mueve.app.conductor.shared.domain.vo.PatenteVO;
import com.mueve.app.conductor.vehiculo.command.shared.domain.Vehiculo;
import com.mueve.app.conductor.vehiculo.command.shared.domain.VehiculoId;
import com.mueve.app.conductor.vehiculo.command.shared.domain.VehiculoRepositorio;
import com.mueve.app.shared.domain.identificador.ConductorId;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Adaptador de salida: implementa el puerto {@link VehiculoRepositorio} con Spring Data JPA.
 */
@Component
public class VehiculoRepositorioAdapter implements VehiculoRepositorio {

    private final VehiculoJpaRepository vehiculoJpaRepository;
    private final VehiculoMapper vehiculoMapper;

    public VehiculoRepositorioAdapter(VehiculoJpaRepository vehiculoJpaRepository, VehiculoMapper vehiculoMapper) {
        this.vehiculoJpaRepository = vehiculoJpaRepository;
        this.vehiculoMapper = vehiculoMapper;
    }

    @Override
    public void guardar(Vehiculo vehiculo) {
        vehiculoJpaRepository.saveAndFlush(vehiculoMapper.aEntidad(vehiculo));
    }

    @Override
    public Optional<Vehiculo> buscarPorId(VehiculoId id) {
        return vehiculoJpaRepository.findById(id.valor()).map(vehiculoMapper::aModelo);
    }

    @Override
    public Optional<Vehiculo> buscarPorConductorId(ConductorId conductorId) {
        return vehiculoJpaRepository.findByConductorId(conductorId.valor()).map(vehiculoMapper::aModelo);
    }

    @Override
    public boolean existeConPatente(PatenteVO patente) {
        return vehiculoJpaRepository.existsByPatente(patente.getValor());
    }

    @Override
    public boolean existeParaConductor(ConductorId conductorId) {
        return vehiculoJpaRepository.existsByConductorId(conductorId.valor());
    }
}
