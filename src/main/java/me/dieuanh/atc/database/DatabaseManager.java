package me.dieuanh.atc.database;

import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.punishment.PunishmentType;

import java.sql.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.logging.Level;

public class DatabaseManager {
    private final DieuAnhATC plugin;
    private final SQLiteDatabase database;
    private final ExecutorService executor;

    public DatabaseManager(DieuAnhATC plugin) {
        this.plugin = plugin;
        this.database = new SQLiteDatabase(plugin);
        this.executor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "DieuAnh-ATC-Database");
            t.setDaemon(true);
            return t;
        });
    }

    /**
     * Initialize the database: connect and create tables.
     */
    public void initialize() {
        executor.submit(() -> {
            try {
                database.connect();
                database.createTables();
                plugin.getLogger().info("Database initialized successfully.");
            } catch (SQLException e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to initialize database", e);
            }
        });
    }

    /**
     * Insert or update a player record.
     */
    public void savePlayer(UUID uuid, String name) {
        executor.submit(() -> {
            try {
                Connection conn = database.getConnection();
                long now = System.currentTimeMillis();
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO players (uuid, name, first_seen, last_seen) VALUES (?, ?, ?, ?) " +
                        "ON CONFLICT(uuid) DO UPDATE SET name = excluded.name, last_seen = excluded.last_seen")) {
                    ps.setString(1, uuid.toString());
                    ps.setString(2, name);
                    ps.setLong(3, now);
                    ps.setLong(4, now);
                    ps.executeUpdate();
                }
            } catch (SQLException e) {
                plugin.getLogger().log(Level.WARNING, "Failed to save player " + uuid, e);
            }
        });
    }

    /**
     * Insert a violation record asynchronously.
     */
    public void insertViolation(Violation violation) {
        executor.submit(() -> {
            try {
                Connection conn = database.getConnection();
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO violations (uuid, check_name, check_type, vl, debug, timestamp, world, x, y, z) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                    ps.setString(1, violation.uuid().toString());
                    ps.setString(2, violation.checkName());
                    ps.setString(3, violation.checkType());
                    ps.setDouble(4, violation.vl());
                    ps.setString(5, violation.debug());
                    ps.setLong(6, violation.timestamp());
                    ps.setString(7, violation.world());
                    ps.setDouble(8, violation.x());
                    ps.setDouble(9, violation.y());
                    ps.setDouble(10, violation.z());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO statistics (check_name, total_flags) VALUES (?, 1) " +
                        "ON CONFLICT(check_name) DO UPDATE SET total_flags = total_flags + 1")) {
                    ps.setString(1, violation.checkName());
                    ps.executeUpdate();
                }
            } catch (SQLException e) {
                plugin.getLogger().log(Level.WARNING, "Failed to insert violation", e);
            }
        });
    }

    /**
     * Insert a punishment record asynchronously.
     */
    public void insertPunishment(Punishment punishment) {
        executor.submit(() -> {
            try {
                Connection conn = database.getConnection();
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO punishments (uuid, case_id, check_name, type, timestamp, duration) " +
                        "VALUES (?, ?, ?, ?, ?, ?)")) {
                    ps.setString(1, punishment.uuid().toString());
                    ps.setString(2, punishment.caseId());
                    ps.setString(3, punishment.checkName());
                    ps.setString(4, punishment.type().name());
                    ps.setLong(5, punishment.timestamp());
                    ps.setString(6, punishment.duration());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO statistics (check_name, total_punishments) VALUES (?, 1) " +
                        "ON CONFLICT(check_name) DO UPDATE SET total_punishments = total_punishments + 1")) {
                    ps.setString(1, punishment.checkName());
                    ps.executeUpdate();
                }
            } catch (SQLException e) {
                plugin.getLogger().log(Level.WARNING, "Failed to insert punishment", e);
            }
        });
    }

    /**
     * Insert a log message asynchronously.
     */
    public void insertLog(UUID uuid, String message) {
        executor.submit(() -> {
            try {
                Connection conn = database.getConnection();
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO logs (uuid, message, timestamp) VALUES (?, ?, ?)")) {
                    ps.setString(1, uuid.toString());
                    ps.setString(2, message);
                    ps.setLong(3, System.currentTimeMillis());
                    ps.executeUpdate();
                }
            } catch (SQLException e) {
                plugin.getLogger().log(Level.WARNING, "Failed to insert log", e);
            }
        });
    }

    /**
     * Get all violations for a player asynchronously.
     *
     * @param uuid the player UUID
     * @return future containing list of violations
     */
    public CompletableFuture<List<Violation>> getPlayerViolations(UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            List<Violation> violations = new ArrayList<>();
            try {
                Connection conn = database.getConnection();
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT * FROM violations WHERE uuid = ? ORDER BY timestamp DESC")) {
                    ps.setString(1, uuid.toString());
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            violations.add(new Violation(
                                    UUID.fromString(rs.getString("uuid")),
                                    rs.getString("check_name"),
                                    rs.getString("check_type"),
                                    rs.getDouble("vl"),
                                    rs.getString("debug"),
                                    rs.getLong("timestamp"),
                                    rs.getString("world"),
                                    rs.getDouble("x"),
                                    rs.getDouble("y"),
                                    rs.getDouble("z")
                            ));
                        }
                    }
                }
            } catch (SQLException e) {
                plugin.getLogger().log(Level.WARNING, "Failed to get violations for " + uuid, e);
            }
            return violations;
        }, executor);
    }

    /**
     * Get all punishments for a player asynchronously.
     *
     * @param uuid the player UUID
     * @return future containing list of punishments
     */
    public CompletableFuture<List<Punishment>> getPlayerPunishments(UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            List<Punishment> punishments = new ArrayList<>();
            try {
                Connection conn = database.getConnection();
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT * FROM punishments WHERE uuid = ? ORDER BY timestamp DESC")) {
                    ps.setString(1, uuid.toString());
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            punishments.add(new Punishment(
                                    UUID.fromString(rs.getString("uuid")),
                                    rs.getString("case_id"),
                                    rs.getString("check_name"),
                                    PunishmentType.valueOf(rs.getString("type")),
                                    rs.getLong("timestamp"),
                                    rs.getString("duration")
                            ));
                        }
                    }
                }
            } catch (SQLException e) {
                plugin.getLogger().log(Level.WARNING, "Failed to get punishments for " + uuid, e);
            }
            return punishments;
        }, executor);
    }

    /**
     * Update a player's risk score.
     */
    public void updateRiskScore(UUID uuid, double score) {
        executor.submit(() -> {
            try {
                Connection conn = database.getConnection();
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE players SET risk_score = ? WHERE uuid = ?")) {
                    ps.setDouble(1, score);
                    ps.setString(2, uuid.toString());
                    ps.executeUpdate();
                }
            } catch (SQLException e) {
                plugin.getLogger().log(Level.WARNING, "Failed to update risk score for " + uuid, e);
            }
        });
    }

    /**
     * Cleanup old records beyond the specified age.
     *
     * @param maxAgeDays maximum age of records to keep in days
     */
    public void cleanup(int maxAgeDays) {
        executor.submit(() -> {
            try {
                Connection conn = database.getConnection();
                long cutoff = System.currentTimeMillis() - (maxAgeDays * 86_400_000L);
                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM violations WHERE timestamp < ?")) {
                    ps.setLong(1, cutoff);
                    int deleted = ps.executeUpdate();
                    plugin.getLogger().info("Cleaned up " + deleted + " old violation records.");
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM logs WHERE timestamp < ?")) {
                    ps.setLong(1, cutoff);
                    int deleted = ps.executeUpdate();
                    plugin.getLogger().info("Cleaned up " + deleted + " old log records.");
                }
            } catch (SQLException e) {
                plugin.getLogger().log(Level.WARNING, "Failed to cleanup database", e);
            }
        });
    }

    /**
     * Shutdown the database manager. Waits for pending operations.
     */
    public void shutdown() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                plugin.getLogger().warning("Database executor did not terminate in time, forcing shutdown.");
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
        database.close();
    }

    /**
     * Get the underlying SQLite database.
     */
    public SQLiteDatabase getDatabase() {
        return database;
    }


    public record Violation(
            UUID uuid,
            String checkName,
            String checkType,
            double vl,
            String debug,
            long timestamp,
            String world,
            double x,
            double y,
            double z
    ) {}

    public record Punishment(
            UUID uuid,
            String caseId,
            String checkName,
            PunishmentType type,
            long timestamp,
            String duration
    ) {}
}



