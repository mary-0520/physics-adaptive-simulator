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
        return new SelectionDecision(
            CONFIG.plugins.get("precision"),
            "Regla 3 [Sistema Óptimo]: Alta precisión activa con Runge-Kutta 4 (Scala)."
        );
    }
}
