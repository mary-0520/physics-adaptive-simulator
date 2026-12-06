package com.poo.physics.core;

import com.poo.physics.api.SimulationContext;

public class PluginSelector {
    public record SelectionDecision(String className, String reason) {}
    private static final AdaptiveConfig CONFIG = AdaptiveConfig.load("config.json");

    public static SelectionDecision select(SimulationContext context) {
        if (context.getFps() < CONFIG.minFpsThreshold) {
            return new SelectionDecision(
                CONFIG.plugins.get("fast"),
                "Prioridad 1 [FPS < " + CONFIG.minFpsThreshold + "]: Rendimiento bajo (" + String.format("%.1f", context.getFps()) + " FPS), prioriza velocidad con Euler."
            );
        }
        if (context.getEnergyErrorPercent() > CONFIG.maxEnergyErrorPercent) {
            return new SelectionDecision(
                CONFIG.plugins.get("stable"),
                "Prioridad 2 [Error > " + CONFIG.maxEnergyErrorPercent + "%]: Error energetico alto (" + String.format("%.2f", context.getEnergyErrorPercent()) + "%), estabiliza con Verlet."
            );
        }
        if (context.isPrecisionMode()) {
            return new SelectionDecision(
                CONFIG.plugins.get("precision"),
                "Prioridad 3 [Modo Precision]: Integracion de alta exactitud con Runge-Kutta 4 (Scala)."
            );
        }
        return new SelectionDecision(
            CONFIG.plugins.get("stable"),
            "Operacion normal estable con Verlet (Java)."
        );
    }
}