# Simulador de Física Adaptable con Plugins Dinámicos (Java + Scala + SQL Server)

## Descripción del Problema
Los motores de simulación física enfrentan un compromiso constante entre **velocidad de ejecución (FPS)** y **estabilidad numérica (conservación de energía)**. Este sistema adapta su algoritmo de integración física en tiempo de ejecución sin recompilar ni detener el núcleo, combinando **Java 21** y **Scala 3** mediante carga dinámica por **Reflection** y persistencia en **SQL Server**.

## Arquitectura Multimódulo (Maven)
- **plugin-api**: Define el contrato común (PhysicsIntegrator), la clase base (AbstractIntegrator) y los DTOs inmutables (PhysicsState, PhysicsInput, SimulationContext).
- **domain**: Modelos de dominio físico.
- **adaptive-core**: Motor de decisión (PluginSelector) y cargador dinámico seguro con validación de contrato (ReflectivePluginLoader).
- **plugins-java**: Implementaciones en Java (EulerIntegrator para bajo rendimiento/FPS y VerletIntegrator para alta desviación energética).
- **plugins-scala**: Implementación funcional de alta precisión en Scala 3 (RK4Integrator - Runge-Kutta de 4to orden).
- **persistence**: Capa de acceso a datos con JDBC hacia Microsoft SQL Server (SimulationRepository y database.sql).
- **launcher**: Orquestador principal (Main) que ejecuta los escenarios adaptables y registra las auditorías.

## Requisitos Previos
- **JDK 21** instalado y configurado en JAVA_HOME.
- **Microsoft SQL Server** (instancia con TCP/IP habilitado y autenticación mixta).
- Ejecutar el script persistence/database.sql en SQL Server Management Studio antes de iniciar.

## Cómo Compilar y Ejecutar (con Maven Wrapper)

1. **Compilar todos los módulos (Java + Scala) y ejecutar pruebas unitarias:**
   - Windows: mvnw.cmd clean test
   - Linux / macOS: ./mvnw clean test

2. **Ejecutar el simulador:**
   - Windows: mvnw.cmd -pl launcher exec:java
   - Linux / macOS: ./mvnw -pl launcher exec:java
