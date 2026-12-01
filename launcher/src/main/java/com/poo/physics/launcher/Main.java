package com.poo.physics.launcher;

import com.poo.physics.api.*;
import com.poo.physics.core.*;
import com.poo.physics.persistence.SimulationRepository;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        PhysicsState initialState = new PhysicsState(0.0, 10.0);
        PhysicsInput input = new PhysicsInput(2.0, 9.8, 0.1);
        SimulationRepository repository = new SimulationRepository();

        List<SimulationContext> scenarios = List.of(
            new SimulationContext(22.0, 1.2, false),
            new SimulationContext(55.0, 7.8, false),
            new SimulationContext(60.0, 0.5, true)
        );

        System.out.println("=== INICIANDO SIMULADOR DE FÍSICA ADAPTABLE ===\n");

        for (int i = 0; i < scenarios.size(); i++) {
            SimulationContext ctx = scenarios.get(i);
            System.out.println("--- Escenario " + (i + 1) + " ---");
            System.out.printf("Monitor -> FPS: %.1f | Error Energía: %.1f%% | Precisión: %b%n",
                    ctx.getFps(), ctx.getEnergyErrorPercent(), ctx.isPrecisionMode());

            try {
                PluginSelector.SelectionDecision decision = PluginSelector.select(ctx);
                System.out.println("Selector -> " + decision.reason());

                PhysicsIntegrator integrator = ReflectivePluginLoader.load(decision.className());
                System.out.println("Reflection -> Plugin cargado: " + integrator.id());

                PhysicsState next = integrator.nextState(initialState, input);
                System.out.println("Resultado -> " + next);

                repository.saveLog(
                    ctx.getFps(),
                    ctx.getEnergyErrorPercent(),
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
    }
}

