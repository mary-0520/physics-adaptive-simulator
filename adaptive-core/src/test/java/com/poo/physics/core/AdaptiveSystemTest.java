package com.poo.physics.core;

import com.poo.physics.api.PhysicsIntegrator;
import com.poo.physics.api.PhysicsInput;
import com.poo.physics.api.PhysicsState;
import com.poo.physics.api.SimulationContext;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AdaptiveSystemTest {

    // Plugin simulado para probar la carga dinámica por Reflection en adaptive-core
    public static class DummyIntegrator implements PhysicsIntegrator {
        @Override public String id() { return "Dummy-Test"; }
        @Override public boolean supports(SimulationContext context) { return true; }
        @Override public PhysicsState nextState(PhysicsState current, PhysicsInput input) {
            return new PhysicsState(current.position() + 1.0, current.velocity());
        }
    }

    @Test
    void shouldSelectEulerWhenFpsAreLow() {
        SimulationContext ctx = new SimulationContext(20.0, 1.0, false);
        var decision = PluginSelector.select(ctx);
        assertEquals("com.poo.physics.plugins.java.EulerIntegrator", decision.className());
    }

    @Test
    void shouldSelectVerletWhenEnergyErrorIsHigh() {
        SimulationContext ctx = new SimulationContext(60.0, 8.5, false);
        var decision = PluginSelector.select(ctx);
        assertEquals("com.poo.physics.plugins.java.VerletIntegrator", decision.className());
    }

    @Test
    void shouldSelectScalaRK4WhenStableAndPrecisionMode() {
        SimulationContext ctx = new SimulationContext(60.0, 0.5, true);
        var decision = PluginSelector.select(ctx);
        assertEquals("com.poo.physics.plugins.scala.RK4Integrator", decision.className());
    }

    @Test
    void shouldLoadAndExecutePluginViaReflection() throws Exception {
        PhysicsIntegrator plugin = ReflectivePluginLoader.load(DummyIntegrator.class.getName());
        PhysicsState next = plugin.nextState(new PhysicsState(0.0, 10.0), new PhysicsInput(2.0, 9.8, 0.1));
        assertNotNull(next);
        assertEquals(1.0, next.position(), 0.001);
    }

    @Test
    void shouldFailSafelyWhenClassDoesNotExist() {
        assertThrows(ClassNotFoundException.class, () -> {
            ReflectivePluginLoader.load("com.poo.physics.plugins.ClaseInexistente");
        });
    }

    @Test
    void shouldFailSafelyWhenClassDoesNotImplementContract() {
        assertThrows(IllegalArgumentException.class, () -> {
            ReflectivePluginLoader.load("java.lang.String");
        });
    }
}


