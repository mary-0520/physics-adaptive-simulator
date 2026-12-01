package com.poo.physics.plugins.scala

import com.poo.physics.api.*

class RK4Integrator extends AbstractIntegrator:

  override def id(): String = "RungeKutta4-Scala (Alta Precisión)"

  override def supports(context: SimulationContext): Boolean =
    context.isPrecisionMode || (context.getFps >= 30.0 && context.getEnergyErrorPercent <= 5.0)

  override def nextState(current: PhysicsState, input: PhysicsInput): PhysicsState =
    validate(current, input)
    val dt = input.deltaTime()
    val a = input.force() / input.mass()

    val k1v = a
    val k1x = current.velocity()

    val k2v = a
    val k2x = current.velocity() + 0.5 * dt * k1v

    val k3v = a
    val k3x = current.velocity() + 0.5 * dt * k2v

    val k4v = a
    val k4x = current.velocity() + dt * k3v

    val finalPosition = current.position() + (dt / 6.0) * (k1x + 2.0 * k2x + 2.0 * k3x + k4x)
    val finalVelocity = current.velocity() + (dt / 6.0) * (k1v + 2.0 * k2v + 2.0 * k3v + k4v)

    PhysicsState(finalPosition, finalVelocity)
