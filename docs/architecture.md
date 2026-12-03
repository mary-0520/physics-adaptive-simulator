# Arquitectura del Simulador de Física Adaptable

## 1. Visión General
El sistema sigue una **Arquitectura de Microkernel (Plugins)** combinada con el **Patrón Strategy** e **Inversión de Dependencias (SOLID)**. El núcleo (daptive-core) opera completamente desacoplado de las implementaciones numéricas concretas (plugins-java y plugins-scala).

## 2. Módulos Maven
- **plugin-api**: Contrato PhysicsIntegrator, validación base AbstractIntegrator y DTOs inmutables.
- **domain**: Entidades físicas (ParticleBody) y reglas de conservación de energía mecánica.
- **daptive-core**: Configuración externa JSON (AdaptiveConfig), motor de decisión (PluginSelector) y carga dinámica por Reflexión (ReflectivePluginLoader).
- **plugins-java**: Implementaciones en Java 21 (EulerIntegrator, VerletIntegrator).
- **plugins-scala**: Implementación funcional de alta precisión en Scala 3 (RK4Integrator).
- **persistence**: Persistencia JDBC con operaciones CRUD completas sobre MySQL 8 (SimulationRepository).
- **launcher**: Orquestación de escenarios, medición de rendimiento en tiempo real y auditoría.

## 3. Flujo de Ejecución
1. El monitor mide el contexto de simulación (ps, energyErrorPercent, precisionMode).
2. PluginSelector consulta los umbrales de config.json y determina el identificador de clase.
3. ReflectivePluginLoader carga la clase dinámicamente con Class.forName(), verifica isAssignableFrom(PhysicsIntegrator.class) e instancia el plugin.
4. Se ejecuta 
extState(), se calcula el error energético real y se registra en MySQL.
