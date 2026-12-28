package com.mueve.app.autenticacion.sesion.command.shared.infrastructure.persistence;

import com.mueve.app.autenticacion.sesion.command.shared.domain.MotivoDeCierreDeSesion;
import com.mueve.app.autenticacion.sesion.command.shared.domain.Sesion;
import com.mueve.app.autenticacion.sesion.command.shared.domain.SesionId;
import com.mueve.app.autenticacion.shared.domain.vo.HashTokenDeRenovacionVO;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.springframework.stereotype.Component;

/**
 * Traduce el modelo {@link Sesion} a/desde {@link SesionEntity}.
 */
@Component
class SesionMapper {

    SesionEntity aEntidad(Sesion sesion) {
        return new SesionEntity(
                sesion.getId().valor(),
                sesion.getVersion(),
                sesion.getUsuarioId().valor(),
                sesion.getHashTokenVigente().getValor(),
                sesion.getIniciadaEn(),
                sesion.getRenovadaEn(),
                sesion.getVenceEn(),
                sesion.getCerradaEn().orElse(null),
                sesion.getMotivoDeCierre().map(Enum::name).orElse(null));
    }

    Sesion aModelo(SesionEntity entidad) {
        return Sesion.reconstituir(
                SesionId.of(entidad.getId()),
                entidad.getVersion(),
                UsuarioId.of(entidad.getUsuarioId()),
                HashTokenDeRenovacionVO.of(entidad.getHashTokenVigente()),
                entidad.getIniciadaEn(),
                entidad.getRenovadaEn(),
                entidad.getVenceEn(),
                entidad.getCerradaEn(),
                entidad.getMotivoDeCierre() == null ? null : MotivoDeCierreDeSesion.valueOf(entidad.getMotivoDeCierre()));
    }
}
