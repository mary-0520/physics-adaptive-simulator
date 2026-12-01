package com.poo.physics.api;

public class SimulationContext {
    private final double fps;
    private final double energyErrorPercent;
    private final boolean precisionMode;

    public SimulationContext(double fps, double energyErrorPercent, boolean precisionMode) {
        this.fps = fps;
        this.energyErrorPercent = energyErrorPercent;
        this.precisionMode = precisionMode;
    }

    public double getFps() { return fps; }
    public double getEnergyErrorPercent() { return energyErrorPercent; }
    public boolean isPrecisionMode() { return precisionMode; }
}
