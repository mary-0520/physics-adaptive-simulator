package com.poo.physics.plugins.java;

import com.poo.physics.api.*;

public class EulerIntegrator extends AbstractIntegrator {
    @Override
    public String id() {
        return "Euler-Java (Rápido / Prioriza FPS)";
    }

    @Override
    public boolean supports(SimulationContext context) {
        return context.getFps() < 30.0;
    }

    @Override
    public PhysicsState nextState(PhysicsState current, PhysicsInput input) {
        validate(current, input);
        double acceleration = input.force() / input.mass();
        double newVelocity = current.velocity() + acceleration * input.deltaTime();
        double newPosition = current.position() + current.velocity() * input.deltaTime();
        return new PhysicsState(newPosition, newVelocity);
    }
}
