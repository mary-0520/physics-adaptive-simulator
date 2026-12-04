package com.poo.physics.core;

import com.poo.physics.api.SimulationContext;

public class PluginSelector {
    public record SelectionDecision(String className, String reason) {}
    private static final AdaptiveConfig CONFIG = AdaptiveConfig.load("config.json");

    public static SelectionDecision select(SimulationContext context) {
        if (context.getFps() < CONFIG.minFpsThreshold) {
            return new SelectionDecision(CONFIG.plugins.get("fast"), "FPS bajos: prioridad velocidad con Euler.");
        }
        if (context.getEnergyErrorPercent() > CONFIG.maxEnergyErrorPercent) {
            return new SelectionDecision(CONFIG.plugins.get("stable"), "Error energetico alto: estabilizacion con Verlet.");
        }
        if (context.isPrecisionMode()) {
            return new SelectionDecision(CONFIG.plugins.get("precision"), "Modo precision activo: integracion exacta con RK4 (Scala).");
        }
        return new SelectionDecision(CONFIG.plugins.get("stable"), "Operacion normal estable con Verlet.");
    }
}