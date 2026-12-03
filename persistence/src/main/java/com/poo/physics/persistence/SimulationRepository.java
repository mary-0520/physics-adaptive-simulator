
package com.poo.physics.persistence;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SimulationRepository {
    private static final String URL = System.getenv().getOrDefault("DB_URL", "jdbc:mysql://localhost:3306/physics_adaptive_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    private static final String USER = System.getenv().getOrDefault("DB_USER", "root");
    private static final String PASS = System.getenv().getOrDefault("DB_PASS", "123456");

    // CREATE
    public int saveLog(double fps, double energyError, String pluginUsed, String reason, double pos, double vel) {
        String sql = "INSERT INTO simulation_logs (fps, energy_error, plugin_used, decision_reason, final_position, final_velocity) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setDouble(1, fps);
            stmt.setDouble(2, energyError);
            stmt.setString(3, pluginUsed);
            stmt.setString(4, reason);
            stmt.setDouble(5, pos);
            stmt.setDouble(6, vel);
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                int id = rs.getInt(1);
                System.out.println("MySQL (CREATE) -> Registro guardado con ID: " + id);
                return id;
            }
        } catch (SQLException e) {
            System.err.println("Error MySQL (CREATE): " + e.getMessage());
        }
        return -1;
    }

    // READ
    public List<String> getAllLogs() {
        List<String> logs = new ArrayList<>();
        String sql = "SELECT id, fps, energy_error, plugin_used, decision_reason, final_position, final_velocity FROM simulation_logs";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                logs.add(String.format("ID=%d | FPS=%.1f | Error=%.1f%% | Plugin=%s | Pos=%.4f | Vel=%.4f",
                        rs.getInt("id"), rs.getDouble("fps"), rs.getDouble("energy_error"),
                        rs.getString("plugin_used"), rs.getDouble("final_position"), rs.getDouble("final_velocity")));
            }
        } catch (SQLException e) {
            System.err.println("Error MySQL (READ): " + e.getMessage());
        }
        return logs;
    }

    // UPDATE
    public boolean updateDecisionReason(int id, String newReason) {
        String sql = "UPDATE simulation_logs SET decision_reason = ? WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newReason);
            stmt.setInt(2, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error MySQL (UPDATE): " + e.getMessage());
            return false;
        }
    }

    // DELETE
    public boolean deleteLog(int id) {
        String sql = "DELETE FROM simulation_logs WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error MySQL (DELETE): " + e.getMessage());
            return false;
        }
    }
}
