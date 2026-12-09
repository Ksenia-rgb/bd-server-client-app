package bd.client.app.service;

import bd.client.app.dao.UserDao;
import bd.client.app.exceptions.AuthException;
import bd.client.app.infrastructure.ConnectionManager;
import bd.client.app.model.AppUser;
import bd.client.app.model.Role;
import bd.client.app.model.UserSession;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.SQLException;

public class AuthService {
    public UserSession authenticate(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new AuthException("Enter login and password");
        }
        String login = username.trim();

        AppUser user;
        try (Connection connection = ConnectionManager.getConnection(Role.ADMIN)) {
            user = UserDao.findByUsername(connection, login).orElseThrow(() -> new AuthException(
                            "Invalid login or password"));
        } catch (SQLException e) {
            throw new AuthException("Connection with DB failed", e);
        }

        if (!user.isActive()) {
            throw new AuthException("Account is blocked");
        }
        if (!BCrypt.checkpw(password, user.passwordHash())) {
            throw new AuthException("Invalid login or password");
        }
        return new UserSession(user, user.role());
    }
}
