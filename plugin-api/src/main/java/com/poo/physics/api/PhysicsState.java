package com.poo.physics.api;

public record PhysicsState(double position, double velocity) {
    @Override
    public String toString() {
        return String.format("Posición: %.4f m | Velocidad: %.4f m/s", position, velocity);
    }
}
