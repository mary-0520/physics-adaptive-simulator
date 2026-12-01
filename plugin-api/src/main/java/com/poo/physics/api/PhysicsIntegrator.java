package com.poo.physics.api;

public interface PhysicsIntegrator {
    String id();
    boolean supports(SimulationContext context);
    PhysicsState nextState(PhysicsState current, PhysicsInput input);
}