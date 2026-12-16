package com.mueve.app.conductor.conductor.command.shared.infrastructure.persistence;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.conductor.command.shared.domain.EstadoConductor;
import com.mueve.app.conductor.shared.domain.vo.CertificadoAntecedentesVO;
import com.mueve.app.conductor.shared.domain.vo.ClaseLicencia;
import com.mueve.app.conductor.shared.domain.vo.CuilVO;
import com.mueve.app.conductor.shared.domain.vo.DniVO;
import com.mueve.app.conductor.shared.domain.vo.LicenciaConducirVO;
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
class ConductorMapper {

    private static final String SEPARADOR = ",";

    ConductorEntity aEntidad(Conductor conductor) {
        LicenciaConducirVO licencia = conductor.getLicencia();
        CertificadoAntecedentesVO certificado = conductor.getCertificadoAntecedentes();
        return new ConductorEntity(
                conductor.getId().valor(),
                conductor.getVersion(),
                conductor.getUsuarioId().valor(),
                conductor.getDni().getValor(),
                conductor.getCuil().getValor(),
                conductor.getEstado().name(),
                conductor.getMotivoSuspension().map(MotivoSuspensionVO::getValor).orElse(null),
                licencia.getNumero(),
                licencia.getClases().stream().map(Enum::name).collect(Collectors.joining(SEPARADOR)),
                licencia.getFechaVencimiento(),
                certificado.getNumero(),
                certificado.getFechaEmision(),
                certificado.registraAntecedentes());
    }

    Conductor aModelo(ConductorEntity entidad) {
        Set<ClaseLicencia> clases = Arrays.stream(entidad.getClasesLicencia().split(SEPARADOR))
                .map(ClaseLicencia::valueOf)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(ClaseLicencia.class)));
        return Conductor.reconstituir(
                ConductorId.of(entidad.getId()),
                entidad.getVersion(),
                UsuarioId.of(entidad.getUsuarioId()),
                DniVO.of(entidad.getDni()),
                CuilVO.of(entidad.getCuil()),
                LicenciaConducirVO.of(entidad.getNumeroLicencia(), clases, entidad.getVencimientoLicencia()),
                CertificadoAntecedentesVO.of(entidad.getNumeroCertificadoAntecedentes(),
                        entidad.getEmisionCertificadoAntecedentes(), entidad.isRegistraAntecedentes()),
                EstadoConductor.valueOf(entidad.getEstado()),
                entidad.getMotivoSuspension() == null ? null : MotivoSuspensionVO.of(entidad.getMotivoSuspension()));
    }
}
