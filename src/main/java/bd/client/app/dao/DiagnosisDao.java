package bd.client.app.dao;

import bd.client.app.exceptions.DataAccessException;
import bd.client.app.model.Diagnosis;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DiagnosisDao {
    public static List<Diagnosis> findAll(Connection connection) {
        String sql = "SELECT id, name FROM diagnosis;";

        List<Diagnosis> list = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    list.add(map(resultSet));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Delete from DB failed", e);
        }
    }

    private static Diagnosis map(ResultSet resultSet) {
        try {
            int id = resultSet.getInt("id");
            String name = resultSet.getString("name");
            return new Diagnosis(id, name);
        } catch (SQLException e) {
            throw new IllegalStateException("ResultSet mapping failed", e);
        }
    }
}
