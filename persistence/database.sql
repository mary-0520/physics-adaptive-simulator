CREATE DATABASE PhysicsAdaptiveDB;
GO
USE PhysicsAdaptiveDB;
GO

CREATE TABLE SimulationLogs (
    id INT IDENTITY(1,1) PRIMARY KEY,
    timestamp DATETIME DEFAULT GETDATE(),
    fps FLOAT NOT NULL,
    energy_error FLOAT NOT NULL,
    plugin_used VARCHAR(100) NOT NULL,
    decision_reason VARCHAR(255) NOT NULL,
    final_position FLOAT NOT NULL,
    final_velocity FLOAT NOT NULL
);
