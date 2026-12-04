package com.poo.physics.persistence;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SimulationRepository {
    private final String url;
    private final String user;
    private final String pass;

    public SimulationRepository() {
        this.url = System.getenv().getOrDefault("DB_URL", "jdbc:mysql://localhost:3306/physics_adaptive_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
        this.user = System.getenv().getOrDefault("DB_USER", "root");
        this.pass = System.getenv("DB_PASS");
    }

    private Connection getConnection() throws SQLException {
        if (pass == null || pass.isBlank()) {
            throw new SQLException("Variable de entorno DB_PASS no configurada. Configure DB_URL, DB_USER y DB_PASS antes de conectar.");
        }
        return DriverManager.getConnection(url, user, pass);
    }

    public int saveLog(double fps, double energyError, String pluginUsed, String reason, double pos, double vel) {
        String sql = "INSERT INTO simulation_logs (fps, energy_error, plugin_used, decision_reason, final_position, final_velocity) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setDouble(1, fps);
            stmt.setDouble(2, energyError);
            stmt.setString(3, pluginUsed);
            stmt.setString(4, reason);
            stmt.setDouble(5, pos);
            stmt.setDouble(6, vel);
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Aviso MySQL (CREATE): " + e.getMessage());
        }
        return -1;
    }

    public List<String> getAllLogs() {
        List<String> logs = new ArrayList<>();
        String sql = "SELECT id, fps, energy_error, plugin_used, final_position, final_velocity FROM simulation_logs";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                logs.add(String.format("ID=%d | FPS=%.1f | Error=%.4f%% | Plugin=%s | Pos=%.4f | Vel=%.4f",
                        rs.getInt("id"), rs.getDouble("fps"), rs.getDouble("energy_error"),
                        rs.getString("plugin_used"), rs.getDouble("final_position"), rs.getDouble("final_velocity")));
            }
        } catch (SQLException e) {
            System.err.println("Aviso MySQL (READ): " + e.getMessage());
        }
        return logs;
    }

    public boolean updateDecisionReason(int id, String newReason) {
        String sql = "UPDATE simulation_logs SET decision_reason = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newReason);
            stmt.setInt(2, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Aviso MySQL (UPDATE): " + e.getMessage());
            return false;
        }
    }

    public boolean deleteLog(int id) {
        String sql = "DELETE FROM simulation_logs WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Aviso MySQL (DELETE): " + e.getMessage());
            return false;
        }
    }
}