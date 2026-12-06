package bd.client.app.dao;

import bd.client.app.model.Role;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDao {
    public static Role detectRole(Connection connection) throws SQLException {
        String sql = "SELECT pg_has_role(current_user, 'app_admin', 'MEMBER')";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getBoolean(1) ? Role.Admin : Role.User;
            }
        }
    }
}
