package com.mueve.app;

import com.mueve.app.soporte.PruebaIntegracion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

class MueveApplicationIT extends PruebaIntegracion {

	@Autowired
	private ApplicationContext contexto;

	@Test
	void debeLevantarElContextoConAmbasBasesDeDatos() {
		assertThat(contexto.containsBean("escrituraDataSource")).isTrue();
		assertThat(contexto.containsBean("lecturaDataSource")).isTrue();
	}

}
