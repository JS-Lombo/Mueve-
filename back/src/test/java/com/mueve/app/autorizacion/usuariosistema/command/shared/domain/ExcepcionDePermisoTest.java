package com.mueve.app.autorizacion.usuariosistema.command.shared.domain;

import com.mueve.app.autorizacion.shared.domain.vo.MotivoExcepcionDePermisoVO;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;

import static com.mueve.app.autorizacion.shared.domain.Permiso.ENVIO_CREAR;
import static com.mueve.app.autorizacion.usuariosistema.command.shared.domain.TipoExcepcionDePermiso.CONCEDIDO;
import static com.mueve.app.autorizacion.usuariosistema.command.shared.domain.TipoExcepcionDePermiso.REVOCADO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExcepcionDePermisoTest {

    private static final MotivoExcepcionDePermisoVO MOTIVO = MotivoExcepcionDePermisoVO.of("Reclamo en revisión");

    @Test
    void unaConcesionConcedeYUnaRevocacionRevoca() {
        ExcepcionDePermiso concesion = ExcepcionDePermiso.concesion(ENVIO_CREAR, MOTIVO);
        ExcepcionDePermiso revocacion = ExcepcionDePermiso.revocacion(ENVIO_CREAR, MOTIVO);

        assertThat(concesion.getTipo()).isEqualTo(CONCEDIDO);
        assertThat(concesion.concede()).isTrue();
        assertThat(concesion.revoca()).isFalse();
        assertThat(revocacion.getTipo()).isEqualTo(REVOCADO);
        assertThat(revocacion.revoca()).isTrue();
        assertThat(revocacion.getPermiso()).isEqualTo(ENVIO_CREAR);
        assertThat(revocacion.getMotivo()).isEqualTo(MOTIVO);
    }

    @Test
    void esIgualAOtraConElMismoPermisoTipoYMotivo() {
        assertThat(ExcepcionDePermiso.of(ENVIO_CREAR, REVOCADO, MOTIVO))
                .isEqualTo(ExcepcionDePermiso.revocacion(ENVIO_CREAR, MOTIVO))
                .isNotEqualTo(ExcepcionDePermiso.concesion(ENVIO_CREAR, MOTIVO));
    }

    @Test
    void exigePermisoTipoYMotivo() {
        assertThatThrownBy(() -> ExcepcionDePermiso.of(null, REVOCADO, MOTIVO))
                .isInstanceOf(ValorInvalidoException.class).extracting("campo").isEqualTo("permiso");
        assertThatThrownBy(() -> ExcepcionDePermiso.of(ENVIO_CREAR, null, MOTIVO))
                .isInstanceOf(ValorInvalidoException.class).extracting("campo").isEqualTo("tipo");
        assertThatThrownBy(() -> ExcepcionDePermiso.of(ENVIO_CREAR, REVOCADO, null))
                .isInstanceOf(ValorInvalidoException.class).extracting("campo").isEqualTo("motivoExcepcionDePermiso");
    }
}
