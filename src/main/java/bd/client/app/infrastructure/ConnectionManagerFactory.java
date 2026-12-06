package bd.client.app.infrastructure;

import io.github.cdimascio.dotenv.Dotenv;

public class ConnectionManagerFactory {
    private final Dotenv dotenv;
    private final String dbUrl;
    private final int maxPoolSize;

    public ConnectionManagerFactory() {
        this.dotenv = Dotenv.load();
        this.dbUrl = getDbUrl();
        this.maxPoolSize = getMaxPoolSize();
    }

    public ConnectionManager create(String username, String password) {
        return new ConnectionManager(dbUrl, username, password, maxPoolSize);
    }

    private String getDbUrl() {
        String res = "jdbc:" + dotenv.get("DB_TYPE");
        res += "://" + dotenv.get("DB_HOST");
        res += ":" + dotenv.get("DB_PORT");
        res += "/" + dotenv.get("DB_DBNAME");
        res += "?charSet=UTF-8";
        return res;
    }

    private int getMaxPoolSize() {
        return Integer.parseInt(dotenv.get("DB_MAX_POOL_SIZE"));
    }
}
