package bd.client.app.infrastructure;

import bd.client.app.model.Role;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import io.github.cdimascio.dotenv.Dotenv;

import java.sql.Connection;
import java.sql.SQLException;

public class ConnectionManager {
    private static final Dotenv dotenv = Dotenv.load();
    private static HikariDataSource userPool;
    private static HikariDataSource adminPool;

    public static void init() {
        initUserPool();
        initAdminPool();
    }

    public static Connection getConnection(Role role) {
        if (role.isAdmin()) {
            return getAdminConnection();
        }
        return getUserConnection();
    }

    public static void shutdown() {
        shutdownUserConnection();
        shutdownAdminConnection();
    }

    private static void initUserPool() {
        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl(getDbUrl());
        hikariConfig.setUsername(getDbUser());
        hikariConfig.setPassword(getDbUserPassword());
        hikariConfig.setMaximumPoolSize(getPoolSize());

        userPool = new HikariDataSource(hikariConfig);

        try (Connection connection = userPool.getConnection()) {
            System.out.println("DB is available from user: " + connection.getMetaData().getURL());
        } catch (SQLException e) {
            throw new IllegalStateException("User connection with DB failed", e);
        }
    }

    private static void initAdminPool() {
        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl(getDbUrl());
        hikariConfig.setUsername(getDbAdmin());
        hikariConfig.setPassword(getDbAdminPassword());
        hikariConfig.setMaximumPoolSize(getPoolSize());

        adminPool = new HikariDataSource(hikariConfig);

        try (Connection connection = adminPool.getConnection()) {
            System.out.println("DB is available from admin: " + connection.getMetaData().getURL());
        } catch (SQLException e) {
            throw new IllegalStateException("User connection with DB failed", e);
        }
    }

    private static Connection getUserConnection() {
        if (userPool == null) {
            throw new IllegalStateException("User ConnectionManager was not initializes");
        }
        try {
            return userPool.getConnection();
        } catch (SQLException e) {
            throw new IllegalStateException("User Connection with DB failed", e);
        }
    }

    private static Connection getAdminConnection() {
        if (adminPool == null) {
            throw new IllegalStateException("Admin ConnectionManager was not initializes");
        }
        try {
            return adminPool.getConnection();
        } catch (SQLException e) {
            throw new IllegalStateException("Admin Connection with DB failed", e);
        }
    }

    private static void shutdownUserConnection() {
        if (userPool != null) {
            userPool.close();
        }
    }

    private static void shutdownAdminConnection() {
        if (adminPool != null) {
            adminPool.close();
        }
    }

    private static String getDbUrl() {
        String res = "jdbc:" + dotenv.get("DB_TYPE");
        res += "://" + dotenv.get("DB_HOST");
        res += ":" + dotenv.get("DB_PORT");
        res += "/" + dotenv.get("DB_DBNAME");
        res += "?charSet=UTF-8";
        return res;
    }

    private static String getDbUser() {
        return dotenv.get("DB_APP_USER");
    }

    private static String getDbAdmin() {
        return dotenv.get("DB_APP_ADMIN");
    }

    private static String getDbUserPassword() {
        return dotenv.get("DB_APP_USER_PASSWORD");
    }

    private static String getDbAdminPassword() {
        return dotenv.get("DB_APP_ADMIN_PASSWORD");
    }

    private static int getPoolSize() {
        return Integer.parseInt(dotenv.get("DB_MAX_POOL_SIZE"));
    }
}
