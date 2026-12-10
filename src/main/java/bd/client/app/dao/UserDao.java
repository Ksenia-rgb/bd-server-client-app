package bd.client.app.dao;

import bd.client.app.exceptions.DataAccessException;
import bd.client.app.model.AppUser;
import bd.client.app.model.Role;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDao {
    private static final String SELECT_BY_USERNAME = """
    SELECT id, login, login_hash, password_hash, role, is_active
    FROM app_users
    WHERE login = ?
    """;

    private static final String SELECT_ALL = """
    SELECT id, login, login_hash, password_hash, role, is_active
    FROM app_users
    ORDER BY login
    """;

    private static final String EXISTS_BY_USERNAME = """
    SELECT 1 FROM app_users WHERE login = ? LIMIT 1
    """;

    private static final String INSERT = """
    INSERT INTO app_users (login, login_hash, password_hash, role, is_active)
    VALUES (?, ?, ?, ?, ?)
    RETURNING id, login, login_hash, password_hash, role, is_active
    """;

    public static Optional<AppUser> findByUsername(Connection connection, String username) {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_BY_USERNAME)) {
            statement.setString(1, username);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Find user fault", e);
        }
    }

    public static List<AppUser> findAll(Connection connection, String username) {
        List<AppUser> list = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(SELECT_BY_USERNAME)) {
            statement.setString(1, username);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Find user fault", e);
        }
        return list;
    }

    public static AppUser insert(Connection connection, AppUser user) {
        try (PreparedStatement statement = connection.prepareStatement(INSERT)) {
            int i = 1;
            statement.setString(i++, user.login());
            statement.setString(i++, user.loginHash());
            statement.setString(i++, user.passwordHash());
            statement.setString(i++, user.role().name());
            statement.setBoolean(i++, user.isActive());
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    throw new DataAccessException("Insert user fault");
                }
                return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Insert user fault", e);
        }
    }

    private static AppUser mapRow(ResultSet rs) throws SQLException {
        return new AppUser(
                rs.getInt("id"),
                rs.getString("login"),
                rs.getString("login_hash"),
                rs.getString("password_hash"),
                Role.valueOf(rs.getString("role")),
                rs.getBoolean("is_active"));

    }
}
