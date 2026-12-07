package com.poo.physics.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ParticleBodyTest {
    @Test
    void testKineticAndPotentialEnergyCalculation() {
        ParticleBody body = new ParticleBody("Esfera-Test", 2.0, 9.8);
        assertEquals("Esfera-Test", body.getName());
        assertEquals(212.0, body.totalMechanicalEnergy(10.0, 4.0), 0.0001);
    }

    @Test
    void testInvalidMassThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new ParticleBody("Invalida", -1.0, 9.8));
    }
}