package com.poo.physics.core;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.util.Map;

public class AdaptiveConfig {
    public double minFpsThreshold = 30.0;
    public double maxEnergyErrorPercent = 5.0;
    public Map<String, String> plugins = Map.of(
        "fast", "com.poo.physics.plugins.java.EulerIntegrator",
        "stable", "com.poo.physics.plugins.java.VerletIntegrator",
        "precision", "com.poo.physics.plugins.scala.RK4Integrator"
    );

    public static AdaptiveConfig load(String path) {
        try {
            File file = new File(path);
            if (file.exists()) {
                return new ObjectMapper().readValue(file, AdaptiveConfig.class);
            }
        } catch (Exception e) {
            System.err.println("Aviso: Usando configuración por defecto (" + e.getMessage() + ")");
        }
        return new AdaptiveConfig();
    }
}
