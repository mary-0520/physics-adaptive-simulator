package com.poo.physics.plugins.java;

import com.poo.physics.api.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JavaIntegratorsTest {
    @Test
    void testEulerAndVerletStepForward() {
        PhysicsState initial = new PhysicsState(10.0, 0.0);
        PhysicsInput input = new PhysicsInput(1.0, -9.8, 0.1);

        PhysicsIntegrator euler = new EulerIntegrator();
        PhysicsState nextEuler = euler.nextState(initial, input);
        assertTrue(euler.id().startsWith("Euler-Java"));
        assertNotNull(nextEuler);

        PhysicsIntegrator verlet = new VerletIntegrator();
        PhysicsState nextVerlet = verlet.nextState(initial, input);
        assertTrue(verlet.id().startsWith("Verlet-Java"));
        assertNotNull(nextVerlet);
    }
}