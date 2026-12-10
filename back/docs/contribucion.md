# Guía de contribución

## 1. Ramas principales
* `main`: Código estable y listo para producción. (No hacer push directo).
* `develop`: Rama de integración para nuevas funcionalidades (opcional al inicio).

## 2. Nombres de ramas
Formato: `<tipo>/<descripción-en-kebab-case>`

* `feat/nombre-funcionalidad`: Nueva característica.
* `fix/nombre-del-error`: Corrección de bugs.
* `chore/tarea-tecnica`: Configuración, arquitectura, dependencias.
* `refactor/modulo-afectado`: Mejoras internas de código sin cambiar lógica.
* `docs/seccion`: Documentación.

## 3. Commits (Conventional Commits)
Formato: `<tipo>(<ámbito>): <descripción breve en imperativo>`

Ejemplos:
* `chore(backend): definir arquitectura inicial de carpetas`
* `feat(auth): agregar endpoint de registro de usuarios`
* `fix(db): corregir timeout en conexión a base de datos`

## 4. Flujo de trabajo
1. Crear rama desde `main` (o `develop`).
2. Hacer commits pequeños y descriptivos.
3. Abrir un Pull Request hacia `develop` antes de fusionar.

## 5. Definición de terminado (DoD)
Un cambio está terminado cuando:
* Respeta la arquitectura descrita en [arquitectura.md](arquitectura.md) (lo verifica `ArquitecturaTest`).
* Cada caso de uso o consulta nueva trae **pruebas unitarias e integración** ([pruebas.md](pruebas.md)).
* `.\mvnw.cmd verify` pasa en local y en CI.
* Si cambia el esquema, incluye la migración Flyway en `db/migration/escritura` o `db/migration/lectura`.
* La documentación de `back/docs/` está actualizada si cambió alguna convención.

## 6. Autoría
Los commits se firman con el nombre y correo del autor configurados en git (`git config user.name`).
