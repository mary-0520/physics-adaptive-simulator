package com.poo.physics.plugins.javaimpl;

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
        assertEquals("Euler-Java", euler.id());
        assertNotNull(nextEuler);

        PhysicsIntegrator verlet = new VerletIntegrator();
        PhysicsState nextVerlet = verlet.nextState(initial, input);
        assertEquals("Verlet-Java", verlet.id());
        assertNotNull(nextVerlet);
    }
}