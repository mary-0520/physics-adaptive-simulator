package com.poo.physics.persistence;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SimulationRepository {
    private final String url;
    private final String user;
    private final String pass;

    public SimulationRepository() {
        Map<String, String> dotEnv = loadDotEnv();
        this.url = resolveVar("DB_URL", dotEnv);
        this.user = resolveVar("DB_USER", dotEnv);
        this.pass = resolveVar("DB_PASS", dotEnv);
    }

    private static String resolveVar(String key, Map<String, String> dotEnv) {
        String envVal = System.getenv(key);
        if (envVal != null && !envVal.isBlank()) return envVal.trim();
        return dotEnv.get(key);
    }

    private static Map<String, String> loadDotEnv() {
        Map<String, String> map = new HashMap<>();
        Path envPath = Path.of(".env");
        if (Files.exists(envPath)) {
            try {
                for (String line : Files.readAllLines(envPath)) {
                    String trimmed = line.trim();
                    if (!trimmed.isEmpty() && !trimmed.startsWith("#") && trimmed.contains("=")) {
                        String[] parts = trimmed.split("=", 2);
                        map.put(parts[0].trim(), parts[1].trim());
                    }
                }
            } catch (IOException ignored) {}
        }
        return map;
    }

    private Connection getConnection() throws SQLException {
        if (url == null || url.isBlank() || user == null || user.isBlank() || pass == null || pass.isBlank()) {
            throw new SQLException("Variables de entorno DB_URL, DB_USER y DB_PASS no configuradas.");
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