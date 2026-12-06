\# Simulador de Física Adaptable con Plugins Dinámicos (Java 21 + Scala 3 + MySQL)



\## Descripción del Problema

Los motores de simulación física enfrentan un compromiso constante entre \*\*velocidad de ejecución (FPS)\*\* y \*\*estabilidad numérica (conservación de energía)\*\*. Este sistema adapta su algoritmo de integración física en tiempo de ejecución sin recompilar ni detener el núcleo, combinando \*\*Java 21\*\* y \*\*Scala 3\*\* mediante carga dinámica por \*\*Reflection\*\*, configuración externa en \*\*JSON\*\* y persistencia \*\*CRUD\*\* en \*\*MySQL\*\*.



\## Arquitectura Multimódulo (Maven)

\- \*\*plugin-api\*\*: Contrato común (`PhysicsIntegrator`), clase base (`AbstractIntegrator`) y DTOs inmutables (`PhysicsState`, `PhysicsInput`, `SimulationContext`).

\- \*\*domain\*\*: Entidades del dominio físico.

\- \*\*adaptive-core\*\*: Lector de configuración JSON (`AdaptiveConfig`), motor de decisión (`PluginSelector`) y cargador dinámico seguro por Reflexión (`ReflectivePluginLoader`).

\- \*\*plugins-java\*\*: Implementaciones en Java (`EulerIntegrator` para bajo rendimiento/FPS y `VerletIntegrator` para alta desviación energética).

\- \*\*plugins-scala\*\*: Implementación de alta precisión en Scala 3 (`RK4Integrator` - Runge-Kutta de 4to orden).

\- \*\*persistence\*\*: Capa de acceso a datos JDBC hacia MySQL con operaciones CRUD completas (`SimulationRepository`).

\- \*\*launcher\*\*: Orquestador principal (`Main`) que ejecuta los escenarios adaptables y audita el CRUD.



\## Configuración, Base de Datos y Documentación

\- \*\*Base de Datos (`db/schema.sql`)\*\*: Ejecutar el script en MySQL 8+ para crear `physics\_adaptive\_db` y la tabla `simulation\_logs`.

\- \*\*Variables de Entorno (`.env.example`)\*\*: Configurar `DB\_URL`, `DB\_USER` y `DB\_PASS`.

\- \*\*Reglas Adaptables (`config.json`)\*\*: Umbrales configurables de FPS y error energético.

\- \*\*Diagramas UML (`docs/diagrams/class-diagram.puml`)\*\* y \*\*Doxygen (`Doxyfile`)\*\*.



\## Cómo Compilar, Probar y Ejecutar (con Maven Wrapper)



1\. \*\*Compilar todos los módulos, ejecutar pruebas unitarias (JUnit 5) y generar reporte de cobertura (JaCoCo):\*\*

&#x20;  - Windows: `mvnw.cmd clean verify`

&#x20;  - Linux / macOS: `./mvnw clean verify`

&#x20;  \*(El reporte HTML de cobertura se genera en `adaptive-core/target/site/jacoco/index.html`)\*.



2\. \*\*Ejecutar el simulador:\*\*

&#x20;  - Windows: `mvnw.cmd -pl launcher exec:java`

&#x20;  - Linux / macOS: `./mvnw -pl launcher exec:java`



