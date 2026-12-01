package com.poo.physics.core;

import com.poo.physics.api.PhysicsIntegrator;

public class ReflectivePluginLoader {
    public static PhysicsIntegrator load(String className) throws Exception {
        Class<?> clazz = Class.forName(className);

        if (!PhysicsIntegrator.class.isAssignableFrom(clazz)) {
            throw new IllegalArgumentException("La clase " + className + " no implementa PhysicsIntegrator.");
        }

        Object instance = clazz.getDeclaredConstructor().newInstance();
        return (PhysicsIntegrator) instance;
    }
}
