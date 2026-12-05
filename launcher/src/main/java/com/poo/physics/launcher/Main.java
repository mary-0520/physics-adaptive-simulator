package com.poo.physics.launcher;

import com.poo.physics.api.*;
import com.poo.physics.core.*;
import com.poo.physics.domain.ParticleBody;
import com.poo.physics.persistence.SimulationRepository;

public class Main {
    public static void main(String[] args) {
        ParticleBody body = new ParticleBody("Cuerpo-Continuo", 2.0, 9.8);
        PhysicsState state = new PhysicsState(10.0, 5.0);
        PhysicsInput input = new PhysicsInput(body.getMass(), -9.8, 0.01);
        SimulationRepository repository = new SimulationRepository();

        double initialEnergy = body.totalMechanicalEnergy(state.position(), state.velocity());
        double measuredFps = 60.0;
        double measuredErrorPct = 0.0;

        System.out.println("=== SIMULADOR CONTINUO ADAPTABLE (METRICAS EN VIVO) ===\n");

        for (int step = 1; step <= 3; step++) {
            boolean precisionRequested = (step == 3);
            SimulationContext liveCtx = new SimulationContext(measuredFps, measuredErrorPct, precisionRequested);

            long t0 = System.nanoTime();
            PluginSelector.SelectionDecision decision = PluginSelector.select(liveCtx);
            try {
                PhysicsIntegrator integrator = ReflectivePluginLoader.load(decision.className());
                for (int frame = 0; frame < 1000; frame++) {
                    state = integrator.nextState(state, input);
                }
                long elapsedNs = System.nanoTime() - t0;
                double elapsedMs = Math.max(0.01, elapsedNs / 1_000_000.0);
                measuredFps = Math.min(240.0, (1000.0 * 1000.0) / elapsedMs);
                double currentEnergy = body.totalMechanicalEnergy(state.position(), state.velocity());
                measuredErrorPct = Math.abs((currentEnergy - initialEnergy) / initialEnergy) * 100.0;

                System.out.println("--- Ciclo " + step + " (1000 frames) ---");
                System.out.println("Algoritmo -> " + integrator.id() + " | " + decision.reason());
                System.out.printf("Metricas Medidas -> FPS: %.1f | Error Energia: %.4f%% | Tiempo: %.3f ms%n",
                        measuredFps, measuredErrorPct, elapsedMs);
                repository.saveLog(measuredFps, measuredErrorPct, integrator.id(), decision.reason(), state.position(), state.velocity());
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }
        }
    }
}