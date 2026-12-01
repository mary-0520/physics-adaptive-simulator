package com.poo.physics.api;

public abstract class AbstractIntegrator implements PhysicsIntegrator {
    protected void validate(PhysicsState current, PhysicsInput input) {
        if (current == null || input == null) {
            throw new IllegalArgumentException("El estado y la entrada física no pueden ser nulos.");
        }
        if (input.mass() <= 0 || input.deltaTime() <= 0) {
            throw new IllegalArgumentException("La masa y el paso de tiempo (dt) deben ser mayores a cero.");
        }
    }
}

