package com.poo.physics.core;

import com.poo.physics.api.SimulationContext;

public class PluginSelector {
    public record SelectionDecision(String className, String reason) {}
    private static final AdaptiveConfig CONFIG = AdaptiveConfig.load("config.json");

    public static SelectionDecision select(SimulationContext context) {
        if (context.getFps() < CONFIG.minFpsThreshold) {
            return new SelectionDecision(
                CONFIG.plugins.get("fast"),
                "Regla 1 [FPS < " + CONFIG.minFpsThreshold + "]: FPS bajos (" + context.getFps() + "), prioriza velocidad."
            );
        }
        if (context.getEnergyErrorPercent() > CONFIG.maxEnergyErrorPercent) {
            return new SelectionDecision(
                CONFIG.plugins.get("stable"),
                "Regla 2 [Error > " + CONFIG.maxEnergyErrorPercent + "%]: Error energético alto (" + context.getEnergyErrorPercent() + "%), estabiliza."
            );
        }
        if (context.isPrecisionMode()) {
            return new SelectionDecision(
                CONFIG.plugins.get("precision"),
                "Regla 3 [Modo Precisión Activo]: Alta precisión con Runge-Kutta 4 (Scala)."
            );
        }
        return new SelectionDecision(
            CONFIG.plugins.get("stable"),
            "Regla 4 [Modo Estándar Estable]: Integración estable con Verlet (Java)."
        );
    }
}
