package com.poo.physics.domain;

public class ParticleBody {
    private final String name;
    private final double mass;
    private final double gravity;

    public ParticleBody(String name, double mass, double gravity) {
        if (mass <= 0) throw new IllegalArgumentException("La masa debe ser positiva");
        this.name = name;
        this.mass = mass;
        this.gravity = gravity;
    }

    public double totalMechanicalEnergy(double height, double velocity) {
        double kinetic = 0.5 * mass * velocity * velocity;
        double potential = mass * Math.abs(gravity) * Math.max(0.0, height);
        return kinetic + potential;
    }

    public String getName() { return name; }
    public double getMass() { return mass; }
}
