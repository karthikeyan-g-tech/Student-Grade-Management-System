package com.studentgrade.database;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages SQLite JDBC connections and automatic schema creation.
 */
public class DatabaseManager {

    public static final String DEFAULT_DB_PATH = "data/student_grades.db";
    private final String jdbcUrl;

    public DatabaseManager() {
        this(DEFAULT_DB_PATH);
    }

    public DatabaseManager(String dbFilePath) {
        if (dbFilePath == null || dbFilePath.isBlank()) {
            throw new IllegalArgumentException("Database path must not be blank.");
        }
        if (dbFilePath.startsWith("jdbc:sqlite:")) {
            this.jdbcUrl = dbFilePath;
        } else {
            ensureParentDirectoryExists(Paths.get(dbFilePath));
            this.jdbcUrl = "jdbc:sqlite:" + dbFilePath;
        }
        initializeSchema();
    }

    private void ensureParentDirectoryExists(Path dbPath) {
        Path parent = dbPath.toAbsolutePath().getParent();
        if (parent != null && !Files.exists(parent)) {
            try {
                Files.createDirectories(parent);
            } catch (IOException e) {
                throw new DatabaseException("Failed to create database directory: " + parent, e);
            }
        }
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl);
    }

    public String getJdbcUrl() {
        return jdbcUrl;
    }

    private void initializeSchema() {
        String createStudentsTable = """
                CREATE TABLE IF NOT EXISTS students (
                    student_id TEXT PRIMARY KEY,
                    name TEXT NOT NULL,
                    department TEXT NOT NULL,
                    semester INTEGER NOT NULL CHECK (semester BETWEEN 1 AND 8),
                    subject1 REAL NOT NULL CHECK (subject1 BETWEEN 0 AND 100),
                    subject2 REAL NOT NULL CHECK (subject2 BETWEEN 0 AND 100),
                    subject3 REAL NOT NULL CHECK (subject3 BETWEEN 0 AND 100),
                    subject4 REAL NOT NULL CHECK (subject4 BETWEEN 0 AND 100),
                    subject5 REAL NOT NULL CHECK (subject5 BETWEEN 0 AND 100),
                    total REAL NOT NULL,
                    average REAL NOT NULL,
                    percentage REAL NOT NULL,
                    grade TEXT NOT NULL,
                    updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
                );
                """;

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(createStudentsTable);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to initialize SQLite database schema.", e);
        }
    }
}
