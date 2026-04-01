/*
 * Decompiled with CFR 0.152.
 */
package se.astridhanson.ahilesbuyer.tools;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;
import lombok.Generated;
import org.bukkit.Bukkit;
import se.astridhanson.ahilesbuyer.Main;
import se.astridhanson.ahilesbuyer.configurations.Config;

public class Database {
    private Connection connection;
    private final Main plugin;
    private final boolean useMySQL;
    private final Config config;
    private ExecutorService dbExecutor = Executors.newFixedThreadPool(4);

    public Database(Main plugin) {
        this.plugin = plugin;
        this.config = plugin.getCfg();
        this.useMySQL = this.config.isMysql();
    }

    public void initDatabase() {
        block7: {
            try {
                if (this.useMySQL) {
                    String host = this.config.getMysqlHost();
                    int port = this.config.getMysqlPort();
                    String database = this.config.getMysqlDatabase();
                    String username = this.config.getMysqlUsername();
                    String password = this.config.getMysqlPassword();
                    String url = "jdbc:mysql://" + host + ":" + port + "/" + database + "?useSSL=false&autoReconnect=true";
                    this.connection = DriverManager.getConnection(url, username, password);
                    if (this.config.isDebug()) {
                        this.plugin.getLogger().info("[AhilesBuyer] Connected to MySQL server: " + host);
                    }
                } else {
                    File dbFile = new File("plugins/AhilesBuyer/data.db");
                    if (!dbFile.getParentFile().exists()) {
                        dbFile.getParentFile().mkdirs();
                    }
                    this.connection = DriverManager.getConnection("jdbc:sqlite:" + dbFile.getAbsolutePath());
                    if (this.config.isDebug()) {
                        this.plugin.getLogger().info("[AhilesBuyer] SQLite database created at: " + dbFile.getAbsolutePath());
                    }
                }
                this.createTable();
            }
            catch (SQLException e) {
                e.printStackTrace();
                if (!this.config.isDebug()) break block7;
                this.plugin.getLogger().warning("[AhilesBuyer] Database connection error: " + e.getMessage());
            }
        }
    }

    private void createTable() {
        try (Statement stmt = this.connection.createStatement();){
            if (this.useMySQL) {
                stmt.executeUpdate("CREATE TABLE IF NOT EXISTS players (uuid VARCHAR(36) PRIMARY KEY,scores DOUBLE DEFAULT 0) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;");
                stmt.executeUpdate("CREATE TABLE IF NOT EXISTS autobuy (uuid VARCHAR(36) PRIMARY KEY,status TINYINT(1) DEFAULT 0,items TEXT,potions TEXT) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;");
            } else {
                stmt.executeUpdate("CREATE TABLE IF NOT EXISTS players (uuid TEXT PRIMARY KEY,scores REAL DEFAULT 0);");
                stmt.executeUpdate("CREATE TABLE IF NOT EXISTS autobuy (uuid TEXT PRIMARY KEY,status INTEGER DEFAULT 0,items TEXT,potions TEXT);");
            }
        }
        catch (SQLException e) {
            e.printStackTrace();
            this.plugin.getLogger().warning("[AhilesBuyer] Failed to create tables: " + e.getMessage());
        }
    }

    public <T> T get(String table, UUID uuid, String column, Function<ResultSet, T> extractor) {
        String sql = "SELECT " + column + " FROM " + table + " WHERE uuid = ?;";
        try (PreparedStatement stmt = this.connection.prepareStatement(sql);){
            stmt.setString(1, uuid.toString());
            ResultSet rs = stmt.executeQuery();
            if (!rs.next()) return null;
            T result = extractor.apply(rs);
            return result;
        }
        catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void set(String table, UUID uuid, String column, Object value) {
        String sql = "UPDATE " + table + " SET " + column + " = ? WHERE uuid = ?;";
        try (PreparedStatement stmt = this.connection.prepareStatement(sql);){
            stmt.setObject(1, value);
            stmt.setString(2, uuid.toString());
            stmt.executeUpdate();
        }
        catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void insertOrUpdateSync(String table, UUID uuid, Map<String, Object> data) {
        if (this.useMySQL) {
            String columns = String.join((CharSequence)", ", data.keySet());
            String placeholders = String.join((CharSequence)", ", Collections.nCopies(data.size(), "?"));
            String updates = String.join((CharSequence)", ", data.keySet().stream().map(col -> col + " = ?").toList());
            String sql = "INSERT INTO " + table + " (uuid, " + columns + ") VALUES (?, " + placeholders + ") ON DUPLICATE KEY UPDATE " + updates + ";";
            try (PreparedStatement stmt = this.connection.prepareStatement(sql);){
                stmt.setString(1, uuid.toString());
                int i = 2;
                for (Object value : data.values()) {
                    stmt.setObject(i++, value);
                }
                for (Object value : data.values()) {
                    stmt.setObject(i++, value);
                }
                stmt.executeUpdate();
            }
            catch (SQLException e) {
                e.printStackTrace();
            }
        } else {
            String columns = String.join((CharSequence)", ", data.keySet());
            String placeholders = String.join((CharSequence)", ", Collections.nCopies(data.size(), "?"));
            String sql = "INSERT OR REPLACE INTO " + table + " (uuid, " + columns + ") VALUES (?, " + placeholders + ")";
            try (PreparedStatement stmt = this.connection.prepareStatement(sql);){
                stmt.setString(1, uuid.toString());
                int i = 2;
                for (Object value : data.values()) {
                    stmt.setObject(i++, value);
                }
                stmt.executeUpdate();
            }
            catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public void insertOrUpdate(String table, UUID uuid, Map<String, Object> data) {
        this.dbExecutor.submit(() -> {
            if (this.useMySQL) {
                String columns = String.join((CharSequence)", ", data.keySet());
                String placeholders = String.join((CharSequence)", ", Collections.nCopies(data.size(), "?"));
                String updates = String.join((CharSequence)", ", data.keySet().stream().map(col -> col + " = ?").toList());
                String sql = "INSERT INTO " + table + " (uuid, " + columns + ") VALUES (?, " + placeholders + ") ON DUPLICATE KEY UPDATE " + updates + ";";
                try (PreparedStatement stmt = this.connection.prepareStatement(sql);){
                    stmt.setString(1, uuid.toString());
                    int i = 2;
                    for (Object value : data.values()) {
                        stmt.setObject(i++, value);
                    }
                    for (Object value : data.values()) {
                        stmt.setObject(i++, value);
                    }
                    stmt.executeUpdate();
                }
                catch (SQLException e) {
                    e.printStackTrace();
                }
            } else {
                String columns = String.join((CharSequence)", ", data.keySet());
                String placeholders = String.join((CharSequence)", ", Collections.nCopies(data.size(), "?"));
                String updates = String.join((CharSequence)", ", data.keySet().stream().map(col -> col + " = ?").toList());
                String sql = "INSERT OR REPLACE INTO " + table + " (uuid, " + columns + ") VALUES (?, " + placeholders + ")";
                try (PreparedStatement stmt = this.connection.prepareStatement(sql);){
                    stmt.setString(1, uuid.toString());
                    int i = 2;
                    for (Object value : data.values()) {
                        stmt.setObject(i++, value);
                    }
                    stmt.executeUpdate();
                }
                catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public void restartExecutor() {
        if (this.dbExecutor != null && !this.dbExecutor.isShutdown()) {
            this.dbExecutor.shutdownNow();
        }
        this.dbExecutor = Executors.newFixedThreadPool(4);
    }

    public boolean playerExists(String table, UUID uuid) throws SQLException {
        boolean bl;
        block8: {
            String sql = "SELECT uuid FROM " + table + " WHERE uuid = ?;";
            PreparedStatement stmt = this.connection.prepareStatement(sql);
            try {
                stmt.setString(1, uuid.toString());
                ResultSet rs = stmt.executeQuery();
                bl = rs.next();
                if (stmt == null) break block8;
            }
            catch (Throwable throwable) {
                try {
                    if (stmt != null) {
                        try {
                            stmt.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (SQLException e) {
                    e.printStackTrace();
                    return false;
                }
            }
            stmt.close();
        }
        return bl;
    }

    public void delete(String table, UUID uuid) throws SQLException {
        String sql = "DELETE FROM " + table + " WHERE uuid = ?;";
        try (PreparedStatement stmt = this.connection.prepareStatement(sql);){
            stmt.setString(1, uuid.toString());
            stmt.executeUpdate();
        }
        catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void closeConnection() {
        try {
            if (this.connection != null && !this.connection.isClosed()) {
                this.connection.close();
                if (this.config.isDebug()) {
                    Bukkit.getLogger().info("[AhilesBuyer] Database connection closed.");
                }
            }
        }
        catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Generated
    public Connection getConnection() {
        return this.connection;
    }

    @Generated
    public ExecutorService getDbExecutor() {
        return this.dbExecutor;
    }
}
