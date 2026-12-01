package com.poo.physics.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class SimulationRepository {
    private static final String URL = "jdbc:sqlserver://localhost;instanceName=SQLEXPRESS04;databaseName=PhysicsAdaptiveDB;encrypt=true;trustServerCertificate=true;";
    private static final String USER = "sa";
    private static final String PASS = "123456";

    public void saveLog(double fps, double energyError, String pluginUsed, String reason, double pos, double vel) {
        String sql = "INSERT INTO SimulationLogs (fps, energy_error, plugin_used, decision_reason, final_position, final_velocity) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDouble(1, fps);
            stmt.setDouble(2, energyError);
            stmt.setString(3, pluginUsed);
            stmt.setString(4, reason);
            stmt.setDouble(5, pos);
            stmt.setDouble(6, vel);

            stmt.executeUpdate();
            System.out.println("SQL Server -> Registro guardado correctamente en PhysicsAdaptiveDB.");

        } catch (SQLException e) {
            System.err.println("Error al conectar con SQL Server: " + e.getMessage());
        }
    }
}
