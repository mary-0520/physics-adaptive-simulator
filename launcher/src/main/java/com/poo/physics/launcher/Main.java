package com.poo.physics.launcher;

import com.poo.physics.api.*;
import com.poo.physics.core.*;
import com.poo.physics.domain.ParticleBody;
import com.poo.physics.persistence.SimulationRepository;

public class Main {
    public static void main(String[] args) {
        ParticleBody body = new ParticleBody("Cuerpo-Adaptable", 2.0, 9.8);
        SimulationRepository repository = new SimulationRepository();

        // Metricas iniciales saludables -> activara RK4 (Scala) en modo precision
        double currentFps = 60.0;
        double currentEnergyErrorPct = 0.2;

        System.out.println("=== SIMULADOR DE FISICA ADAPTABLE (METRICAS REALES EN VIVO) ===\n");

        for (int cycle = 1; cycle <= 3; cycle++) {
            boolean precisionMode = (cycle == 1);
            SimulationContext liveContext = new SimulationContext(currentFps, currentEnergyErrorPct, precisionMode);

            PhysicsState state = new PhysicsState(10.0, 5.0);
            // En el ciclo 2 usamos paso grande (dt = 0.5) para provocar desviacion energetica real
            double dt = (cycle == 2) ? 0.5 : 0.01;
            PhysicsInput input = new PhysicsInput(body.getMass(), -9.8, dt);
            double cycleInitialEnergy = body.totalMechanicalEnergy(state.position(), state.velocity());

            long t0 = System.nanoTime();
            PluginSelector.SelectionDecision decision = PluginSelector.select(liveContext);

            try {
                PhysicsIntegrator integrator = ReflectivePluginLoader.load(decision.className());
                int frames = (cycle == 2) ? 50000 : 100;
                for (int f = 0; f < frames; f++) {
                    state = integrator.nextState(state, input);
                }
                long elapsedNs = System.nanoTime() - t0;
                double elapsedMs = Math.max(0.001, elapsedNs / 1_000_000.0);

                // Calculo real de FPS y error energetico que alimentan el siguiente ciclo
                currentFps = Math.min(240.0, (frames * 1000.0) / elapsedMs);
                double finalEnergy = body.totalMechanicalEnergy(state.position(), state.velocity());
                currentEnergyErrorPct = Math.abs((finalEnergy - cycleInitialEnergy) / cycleInitialEnergy) * 100.0;

                System.out.println("--- Ciclo " + cycle + " (" + frames + " frames) ---");
                System.out.println("Algoritmo Seleccionado -> " + integrator.id());
                System.out.println("Motivo -> " + decision.reason());
                System.out.printf("Metricas Reales -> FPS: %.1f | Error Energia: %.4f%% | Tiempo: %.3f ms%n",
                        currentFps, currentEnergyErrorPct, elapsedMs);
                System.out.println("Estado Final -> " + state);

                repository.saveLog(currentFps, currentEnergyErrorPct, integrator.id(), decision.reason(), state.position(), state.velocity());
                System.out.println();
            } catch (Exception e) {
                System.err.println("Error en ciclo " + cycle + ": " + e.getMessage());
            }
        }

        // Auditoria CRUD en MySQL
        System.out.println("=== AUDITORIA CRUD EN MYSQL ===");
        int tempId = repository.saveLog(60.0, 0.1, "Test-CRUD", "Registro temporal", 0.0, 0.0);
        if (tempId > 0) {
            System.out.println("MySQL (UPDATE) -> " + repository.updateDecisionReason(tempId, "Actualizado CRUD"));
            System.out.println("MySQL (DELETE) -> " + repository.deleteLog(tempId));
        }
        repository.getAllLogs().forEach(System.out::println);
    }
}