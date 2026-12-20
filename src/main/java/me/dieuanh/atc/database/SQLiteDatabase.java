package me.dieuanh.atc.database;

import me.dieuanh.atc.DieuAnhATC;

import java.io.File;
import java.sql.*;
import java.util.logging.Level;

public class SQLiteDatabase {
    private final DieuAnhATC plugin;
    private Connection connection;
    private final String dbPath;

    public SQLiteDatabase(DieuAnhATC plugin) {
        this.plugin = plugin;
        this.dbPath = new File(plugin.getDataFolder(), "data.db").getAbsolutePath();
    }

    /**
     * Open the SQLite connection.
     *
     * @throws SQLException if the connection cannot be established
     */
    public void connect() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            return;
        }
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            plugin.getLogger().log(Level.SEVERE, "SQLite JDBC driver not found", e);
            throw new SQLException("SQLite driver not found", e);
        }
        connection = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
        connection.setAutoCommit(true);

        try (Statement stmt = connection.createStatement()) {
            stmt.execute("PRAGMA journal_mode=WAL");
            stmt.execute("PRAGMA synchronous=NORMAL");
            stmt.execute("PRAGMA foreign_keys=ON");
        }
    }

    /**
     * Create all required tables if they don't exist.
     */
    public void createTables() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS players (
                    uuid TEXT PRIMARY KEY,
                    name TEXT NOT NULL,
                    first_seen INTEGER NOT NULL,
                    last_seen INTEGER NOT NULL,
                    risk_score REAL DEFAULT 0.0
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS violations (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    uuid TEXT NOT NULL,
                    check_name TEXT NOT NULL,
                    check_type TEXT NOT NULL,
                    vl REAL NOT NULL,
                    debug TEXT,
                    timestamp INTEGER NOT NULL,
                    world TEXT,
                    x REAL,
                    y REAL,
                    z REAL,
                    FOREIGN KEY (uuid) REFERENCES players(uuid) ON DELETE CASCADE
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS logs (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    uuid TEXT NOT NULL,
                    message TEXT NOT NULL,
                    timestamp INTEGER NOT NULL,
                    FOREIGN KEY (uuid) REFERENCES players(uuid) ON DELETE CASCADE
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS punishments (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    uuid TEXT NOT NULL,
                    case_id TEXT NOT NULL,
                    check_name TEXT NOT NULL,
                    type TEXT NOT NULL,
                    timestamp INTEGER NOT NULL,
                    duration TEXT,
                    FOREIGN KEY (uuid) REFERENCES players(uuid) ON DELETE CASCADE
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS statistics (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    check_name TEXT NOT NULL UNIQUE,
                    total_flags INTEGER DEFAULT 0,
                    total_punishments INTEGER DEFAULT 0
                )
            """);

            stmt.execute("CREATE INDEX IF NOT EXISTS idx_violations_uuid ON violations(uuid)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_violations_timestamp ON violations(timestamp)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_violations_check ON violations(check_name)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_punishments_uuid ON punishments(uuid)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_punishments_timestamp ON punishments(timestamp)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_logs_uuid ON logs(uuid)");
        }
    }

    /**
     * Get the active connection.
     *
     * @return the SQLite connection
     */
    public Connection getConnection() {
        return connection;
    }

    /**
     * Check if the connection is valid.
     *
     * @return true if connected and valid
     */
    public boolean isConnected() {
        try {
            return connection != null && !connection.isClosed() && connection.isValid(3);
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Close the SQLite connection.
     */
    public void close() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                plugin.getLogger().log(Level.WARNING, "Failed to close SQLite connection", e);
            }
        }
    }
}
