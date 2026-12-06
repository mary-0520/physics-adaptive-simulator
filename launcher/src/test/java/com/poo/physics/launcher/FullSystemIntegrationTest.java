package com.poo.physics.launcher;

import com.poo.physics.api.*;
import com.poo.physics.core.*;
import com.poo.physics.persistence.SimulationRepository;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class FullSystemIntegrationTest {

    @Test
    void testThreeAdaptiveScenariosAndReflection() throws Exception {
        PhysicsState state = new PhysicsState(10.0, 5.0);
        PhysicsInput input = new PhysicsInput(2.0, -9.8, 0.05);

        // Escenario 1: Error energetico alto -> Verlet (Java)
        var d1 = PluginSelector.select(new SimulationContext(60.0, 8.5, false));
        PhysicsIntegrator p1 = ReflectivePluginLoader.load(d1.className());
        assertTrue(p1.id().contains("Verlet"));
        assertNotNull(p1.nextState(state, input));

        // Escenario 2: FPS bajos -> Euler (Java)
        var d2 = PluginSelector.select(new SimulationContext(18.0, 1.0, false));
        PhysicsIntegrator p2 = ReflectivePluginLoader.load(d2.className());
        assertTrue(p2.id().contains("Euler"));
        assertNotNull(p2.nextState(state, input));

        // Escenario 3: Modo precision -> RK4 (Scala)
        var d3 = PluginSelector.select(new SimulationContext(60.0, 0.2, true));
        PhysicsIntegrator p3 = ReflectivePluginLoader.load(d3.className());
        assertTrue(p3.id().contains("RungeKutta4"));
        assertNotNull(p3.nextState(state, input));
    }

    @Test
    void testFullCrudWhenMySqlAvailable() {
        String pass = System.getenv("DB_PASS");
        if (pass == null || pass.isBlank()) return;

        SimulationRepository repo = new SimulationRepository();
        int id = repo.saveLog(60.0, 0.5, "JUnit-CRUD-Plugin", "Prueba CRUD", 1.5, 2.5);
        assertTrue(id > 0, "CREATE debe devolver ID generado");

        List<String> logs = repo.getAllLogs();
        assertFalse(logs.isEmpty(), "READ debe listar registros");

        assertTrue(repo.updateDecisionReason(id, "CRUD Actualizado"), "UPDATE debe modificar el registro");
        assertTrue(repo.deleteLog(id), "DELETE debe eliminar el registro");
    }
}