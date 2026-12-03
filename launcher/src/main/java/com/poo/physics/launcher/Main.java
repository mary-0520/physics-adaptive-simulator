package com.poo.physics.launcher;

import com.poo.physics.api.*;
import com.poo.physics.core.*;
import com.poo.physics.domain.ParticleBody;
import com.poo.physics.persistence.SimulationRepository;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        ParticleBody body = new ParticleBody("Proyectil-Prueba", 2.0, 9.8);
        PhysicsState initialState = new PhysicsState(10.0, 5.0);
        PhysicsInput input = new PhysicsInput(body.getMass(), -9.8, 0.1);
        SimulationRepository repository = new SimulationRepository();

        double initialEnergy = body.totalMechanicalEnergy(initialState.position(), initialState.velocity());

        List<SimulationContext> scenarios = List.of(
            new SimulationContext(22.0, 1.2, false),
            new SimulationContext(55.0, 7.8, false),
            new SimulationContext(60.0, 0.5, true)
        );

        System.out.println("=== INICIANDO SIMULADOR DE FÍSICA ADAPTABLE (MYSQL + JSON) ===\n");

        for (int i = 0; i < scenarios.size(); i++) {
            SimulationContext ctx = scenarios.get(i);
            System.out.println("--- Escenario " + (i + 1) + " ---");

            try {
                long startTime = System.nanoTime();
                PluginSelector.SelectionDecision decision = PluginSelector.select(ctx);
                PhysicsIntegrator integrator = ReflectivePluginLoader.load(decision.className());
                PhysicsState next = integrator.nextState(initialState, input);
                long elapsedNs = System.nanoTime() - startTime;

                double elapsedMs = Math.max(0.001, elapsedNs / 1_000_000.0);
                double measuredFps = Math.min(240.0, 1000.0 / elapsedMs);
                double finalEnergy = body.totalMechanicalEnergy(next.position(), next.velocity());
                double energyErrorPct = Math.abs((finalEnergy - initialEnergy) / initialEnergy) * 100.0;

                System.out.println("Algoritmo -> " + integrator.id());
                System.out.println("Motivo -> " + decision.reason());
                System.out.printf("Métricas Reales -> Tiempo: %.3f ms | FPS Medidos: %.1f | Error Energía: %.4f%%%n",
                        elapsedMs, measuredFps, energyErrorPct);
                System.out.println("Resultado -> " + next);

                repository.saveLog(
                    measuredFps,
                    energyErrorPct,
                    integrator.id(),
                    decision.reason(),
                    next.position(),
                    next.velocity()
                );
                System.out.println();
            } catch (Exception e) {
                System.err.println("Error en simulación: " + e.getMessage());
            }
        }

        System.out.println("=== AUDITORÍA CRUD EN MYSQL ===");
        int tempId = repository.saveLog(60.0, 0.1, "Test-CRUD", "Registro temporal", 0.0, 0.0);
        if (tempId > 0) {
            System.out.println("MySQL (UPDATE) -> " + repository.updateDecisionReason(tempId, "Actualizado CRUD"));
            System.out.println("MySQL (DELETE) -> " + repository.deleteLog(tempId));
        }
        repository.getAllLogs().forEach(System.out::println);
    }
}
