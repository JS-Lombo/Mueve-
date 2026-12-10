package com.mueve.app.conductor.conductor.command.shared.infrastructure.persistence;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.conductor.command.shared.domain.EstadoConductor;
import com.mueve.app.conductor.shared.domain.vo.CategoriaLicencia;
import com.mueve.app.conductor.shared.domain.vo.LicenciaConduccionVO;
import com.mueve.app.conductor.shared.domain.vo.MotivoSuspensionVO;
import com.mueve.app.shared.domain.identificador.ConductorId;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Traduce el modelo {@link Conductor} a/desde {@link ConductorEntity}.
 */
@Component
public class ConductorMapper {

    private static final String SEPARADOR = ",";

    public ConductorEntity aEntidad(Conductor conductor) {
        LicenciaConduccionVO licencia = conductor.getLicencia();
        return new ConductorEntity(
                conductor.getId().valor(),
                conductor.getVersion(),
                conductor.getUsuarioId().valor(),
                conductor.getEstado().name(),
                conductor.getMotivoSuspension().map(MotivoSuspensionVO::getValor).orElse(null),
                licencia.getNumero(),
                licencia.getCategorias().stream().map(Enum::name).collect(Collectors.joining(SEPARADOR)),
                licencia.getFechaVencimiento());
    }

    public Conductor aModelo(ConductorEntity entidad) {
        Set<CategoriaLicencia> categorias = Arrays.stream(entidad.getCategoriasLicencia().split(SEPARADOR))
                .map(CategoriaLicencia::valueOf)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(CategoriaLicencia.class)));
        return Conductor.reconstituir(
                ConductorId.of(entidad.getId()),
                entidad.getVersion(),
                UsuarioId.of(entidad.getUsuarioId()),
                LicenciaConduccionVO.of(entidad.getNumeroLicencia(), categorias, entidad.getVencimientoLicencia()),
                EstadoConductor.valueOf(entidad.getEstado()),
                entidad.getMotivoSuspension() == null ? null : MotivoSuspensionVO.of(entidad.getMotivoSuspension()));
    }
}
