package com.poo.physics.plugins.java;

import com.poo.physics.api.*;

public class VerletIntegrator extends AbstractIntegrator {
    @Override
    public String id() {
        return "Verlet-Java (Estable / Control de Energía)";
    }

    @Override
    public boolean supports(SimulationContext context) {
        return context.getEnergyErrorPercent() > 5.0;
    }

    @Override
    public PhysicsState nextState(PhysicsState current, PhysicsInput input) {
        validate(current, input);
        double dt = input.deltaTime();
        double acceleration = input.force() / input.mass();
        
        double newPosition = current.position() + current.velocity() * dt + 0.5 * acceleration * dt * dt;
        double newVelocity = current.velocity() + acceleration * dt;
        return new PhysicsState(newPosition, newVelocity);
    }
}
