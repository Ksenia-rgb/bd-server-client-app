package bd.client.app.service;

import bd.client.app.dao.UserDao;
import bd.client.app.exceptions.AuthException;
import bd.client.app.infrastructure.ConnectionManager;
import bd.client.app.infrastructure.ConnectionManagerFactory;
import bd.client.app.model.AppUser;
import bd.client.app.model.Role;
import bd.client.app.model.UserSession;
import com.zaxxer.hikari.pool.HikariPool;

import java.sql.Connection;
import java.sql.SQLException;

public class AuthService {
    private final ConnectionManagerFactory factory;

    public AuthService() {
        this.factory = new ConnectionManagerFactory();
    }

    public UserSession authenticate(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new AuthException("Enter login and password");
        }
        String login = username.trim();
        try {
            ConnectionManager connectionManager = factory.create(login, password);
            try (Connection connection = connectionManager.getConnection()) {
                Role role = UserDao.detectRole(connection);
                AppUser user = new AppUser(login, password);
                return new UserSession(user, role, connectionManager);
            }
        } catch (SQLException | HikariPool.PoolInitializationException e) {
            throw new AuthException("Invalid login or password");
        } catch (RuntimeException e) {
            throw new AuthException("Connection with DB failed");
        }
    }
}
