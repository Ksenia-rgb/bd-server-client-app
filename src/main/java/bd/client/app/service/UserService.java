package bd.client.app.service;

import bd.client.app.dao.UserDao;
import bd.client.app.exceptions.*;
import bd.client.app.model.AppUser;
import bd.client.app.model.Role;
import bd.client.app.infrastructure.ConnectionManager;
import bd.client.app.model.UserSession;
import io.github.cdimascio.dotenv.Dotenv;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.SQLException;

public class UserService {
    private final UserSession userSession;
    private final String usernameHashKey;

    public UserService(UserSession session) {
        this.userSession = session;

        Dotenv env = Dotenv.load();
        this.usernameHashKey = env.get("USERNAME_HASH_KEY");
    }

    public AppUser createUser(String username, String plainPassword, Role role) {
        requireAdmin();
        validate(username, plainPassword, role);

        String trimmed = username.trim();
        String usernameHash = hashUsername(trimmed, usernameHashKey);
        String passwordHash = BCrypt.hashpw(plainPassword, BCrypt.gensalt());

        try (Connection connection = ConnectionManager.getConnection(Role.ADMIN)) {
            return UserDao.insert(connection, AppUser.newUser(trimmed, usernameHash, passwordHash, role));
        } catch (SQLException e) {
            throw new DataAccessException("Create user failed", e);
        } catch (DataAccessException e) {
            throw translate(e);
        }
    }

    private void requireAdmin() {
        if (!userSession.role().isAdmin()) {
            throw new BusinessException("No permissions to create users");
        }
    }

    private void validate(String username, String password, Role role) {
        if (username == null || username.isBlank() || username.trim().length() < 3) {
            throw new ValidationException("Login must be longer than 3 symbols");
        }
        if (password == null || password.length() < 8) {
            throw new ValidationException("Password must be longer than 8 symbols");
        }
        if (role == null) {
            throw new ValidationException("Select role");
        }
    }

    private static String hashUsername(String username, String secret) {
        try {
            var mac = javax.crypto.Mac.getInstance("HmacSHA256");
            mac.init(new javax.crypto.spec.SecretKeySpec(
                    secret.getBytes(java.nio.charset.StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] bytes = mac.doFinal(username.toLowerCase(java.util.Locale.ROOT)
                            .getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(bytes);
        } catch (Exception e) {
            throw new IllegalStateException("Hash error", e);
        }
    }

    private AppException translate(DataAccessException e) {
        SQLException sql = findSqlException(e);
        if (sql == null) {
            return new DataAccessException("DB exception fault", e);
        }

        return switch (sql.getSQLState()) {
            case "23505" -> new ValidationException("User with this login already exists");
            case "23502" -> new ValidationException("Required field is not filled in");
            case "42501" -> new BusinessException("No permissions for operation");
            default -> new DataAccessException("DB exception fault: " + sql.getMessage(), e);
        };
    }

    private static SQLException findSqlException(Throwable t) {
        while (t != null) {
            if (t instanceof SQLException s) {
                return s;
            }
            t = t.getCause();
        }
        return null;
    }
}
