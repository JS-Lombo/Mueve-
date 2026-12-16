package com.mueve.app.conductor.shared.domain.vo;

/**
 * Clases de la Licencia Nacional de Conducir de Argentina (Ley 24.449, art. 16, y su reglamentación)
 * relevantes para transportar envíos. Las de pasajeros (D) y maquinaria (E.2, F, G) no aplican.
 *
 * <p>Se guarda el nombre del enum; {@link #getCodigo()} es la forma impresa en la licencia.
 */
public enum ClaseLicencia {

    A_1_1("A.1.1", "Ciclomotores"),
    A_1_2("A.1.2", "Motocicletas de baja cilindrada"),
    A_1_3("A.1.3", "Motocicletas de cilindrada media"),
    A_1_4("A.1.4", "Motocicletas de alta cilindrada"),
    A_2_1("A.2.1", "Triciclos y cuatriciclos de baja cilindrada"),
    A_2_2("A.2.2", "Triciclos y cuatriciclos de alta cilindrada"),
    B_1("B.1", "Automóviles, camionetas y casas rodantes motorizadas de hasta 3.500 kg"),
    B_2("B.2", "Vehículos de la clase B.1 con acoplado liviano o casa rodante no motorizada"),
    C_1("C.1", "Camiones sin acoplado y los vehículos de la clase B (menor peso)"),
    C_2("C.2", "Camiones sin acoplado y los vehículos de la clase B (peso intermedio)"),
    C_3("C.3", "Camiones sin acoplado y los vehículos de la clase B (mayor peso)"),
    E_1("E.1", "Camiones articulados o con acoplado y los vehículos de las clases B y C");

    private final String codigo;
    private final String descripcion;

    ClaseLicencia(String codigo, String descripcion) {
        this.codigo = codigo;
        this.descripcion = descripcion;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return codigo;
    }
}
