package bd.client.app.infrastructure;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import io.github.cdimascio.dotenv.Dotenv;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionManager {
    private static final Dotenv dotenv = Dotenv.load();
    private static HikariDataSource userPool;
    private static HikariDataSource adminPool;

    public static void initUserPool() {
        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl(getDbUrl());
        hikariConfig.setUsername(getDbUser());
        hikariConfig.setPassword(getDbUserPassword());
        hikariConfig.setMaximumPoolSize(getUserPoolSize());

        userPool = new HikariDataSource(hikariConfig);

        try (Connection connection = userPool.getConnection()) {
            System.out.println("DB is available from user: " + connection.getMetaData().getURL());
        } catch (SQLException e) {
            throw new IllegalStateException("User connection with DB failed", e);
        }
    }

    public static void initAdminPool() {
        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl(getDbUrl());
        hikariConfig.setUsername(getDbAdmin());
        hikariConfig.setPassword(getDbAdminPassword());
        hikariConfig.setMaximumPoolSize(getAdminPoolSize());

        adminPool = new HikariDataSource(hikariConfig);

        try (Connection connection = adminPool.getConnection()) {
            System.out.println("DB is available from admin: " + connection.getMetaData().getURL());
        } catch (SQLException e) {
            throw new IllegalStateException("User connection with DB failed", e);
        }
    }

    public static Connection getUserConnection() {
        if (userPool == null) {
            throw new IllegalStateException("User ConnectionManager was not initializes");
        }
        try {
            return userPool.getConnection();
        } catch (SQLException e) {
            throw new IllegalStateException("User Connection with DB failed", e);
        }
    }

    public static Connection getAdminConnection() {
        if (adminPool == null) {
            throw new IllegalStateException("Admin ConnectionManager was not initializes");
        }
        try {
            return adminPool.getConnection();
        } catch (SQLException e) {
            throw new IllegalStateException("Admin Connection with DB failed", e);
        }
    }

    public static void shutdownUserConnection() {
        if (userPool != null) {
            userPool.close();
        }
    }

    public static void shutdownAdminConnection() {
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

    private static int getUserPoolSize() {
        return Integer.parseInt(dotenv.get("DB_APP_USER_POOL_SIZE"));
    }

    private static int getAdminPoolSize() {
        return Integer.parseInt(dotenv.get("DB_APP_ADMIN_POOL_SIZE"));
    }
}
