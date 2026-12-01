package com.poo.physics.core;

import com.poo.physics.api.SimulationContext;

public class PluginSelector {
    public record SelectionDecision(String className, String reason) {}

    public static SelectionDecision select(SimulationContext context) {
        if (context.getFps() < 30.0) {
            return new SelectionDecision(
                "com.poo.physics.plugins.java.EulerIntegrator",
                "FPS bajos (" + context.getFps() + " < 30): se prioriza velocidad de cálculo con Euler."
            );
        }
        if (context.getEnergyErrorPercent() > 5.0) {
            return new SelectionDecision(
                "com.poo.physics.plugins.java.VerletIntegrator",
                "Error de energía alto (" + context.getEnergyErrorPercent() + "% > 5%): se estabiliza con Verlet."
            );
        }
        return new SelectionDecision(
            "com.poo.physics.plugins.scala.RK4Integrator",
            "Sistema estable y modo precisión activo: se usa Runge-Kutta 4 en Scala."
        );
    }
}
