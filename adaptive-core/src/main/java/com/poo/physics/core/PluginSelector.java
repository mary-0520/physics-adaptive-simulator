
package com.poo.physics.core;

import com.poo.physics.api.SimulationContext;

public class PluginSelector {
    public record SelectionDecision(String className, String reason) {}
    private static final AdaptiveConfig CONFIG = AdaptiveConfig.load("config.json");

    public static SelectionDecision select(SimulationContext context) {
        if (context.isPrecisionMode()) {
            return new SelectionDecision(
                CONFIG.plugins.get("precision"),
                "Prioridad 1 [Modo Precisión Activo]: Integración de alta precisión con Runge-Kutta 4 (Scala)."
            );
        }
        if (context.getFps() < CONFIG.minFpsThreshold) {
            return new SelectionDecision(
                CONFIG.plugins.get("fast"),
                "Prioridad 2 [FPS < " + CONFIG.minFpsThreshold + "]: FPS bajos (" + context.getFps() + "), prioriza velocidad con Euler."
            );
        }
        if (context.getEnergyErrorPercent() > CONFIG.maxEnergyErrorPercent) {
            return new SelectionDecision(
                CONFIG.plugins.get("stable"),
                "Prioridad 3 [Error > " + CONFIG.maxEnergyErrorPercent + "%]: Error energético alto (" + context.getEnergyErrorPercent() + "%), estabiliza con Verlet."
            );
        }
        return new SelectionDecision(
            CONFIG.plugins.get("stable"),
            "Operación estándar estable con Verlet (Java)."
        );
    }
}
