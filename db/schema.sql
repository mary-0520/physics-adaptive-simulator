CREATE DATABASE IF NOT EXISTS physics_adaptive_db;
USE physics_adaptive_db;

CREATE TABLE IF NOT EXISTS simulation_logs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fps DOUBLE NOT NULL,
    energy_error DOUBLE NOT NULL,
    plugin_used VARCHAR(100) NOT NULL,
    decision_reason VARCHAR(255) NOT NULL,
    final_position DOUBLE NOT NULL,
    final_velocity DOUBLE NOT NULL
);
