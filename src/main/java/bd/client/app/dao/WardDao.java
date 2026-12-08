package bd.client.app.dao;

import bd.client.app.exceptions.DataAccessException;
import bd.client.app.model.Ward;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WardDao {
    public static List<Ward> findAvailable(Connection connection, int diagnosisId, int currentWardId, int patientId) {
        String sql = """
        SELECT w.id AS id, w.name AS name, w.max_count AS max_count,
            wv.max_count - wv.occupied AS free_places,
            (w.id = ?) AS is_current
        FROM wards w
        JOIN wards_view wv ON wv.ward_id = w.id
        WHERE (wv.occupied < wv.max_count OR w.id = ?)
            AND (
                NOT EXISTS (
                    SELECT 1 FROM people p
                    WHERE p.ward_id = w.id AND p.id IS DISTINCT FROM ?
                )
                OR
                EXISTS (
                    SELECT 1 FROM people p
                    WHERE p.ward_id = w.id AND p.diagnosis_id = ? AND p.id IS DISTINCT FROM ?
                )
              )
        ORDER BY is_current DESC, w.name;
        """;
        List<Ward> list = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            int i = 1;
            statement.setInt(i++, currentWardId);
            statement.setInt(i++, currentWardId);
            statement.setInt(i++, patientId);
            statement.setInt(i++, diagnosisId);
            statement.setInt(i++, patientId);
            try (ResultSet res = statement.executeQuery()) {
                while (res.next()) {
                    list.add(map(res));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Find available wards fault", e);
        }
    }

    private static Ward map(ResultSet resultSet) {
        try {
            int id = resultSet.getInt("id");
            String name = resultSet.getString("name");
            int maxCount = resultSet.getInt("max_count");
            int freePlaces = resultSet.getInt("free_places");
            boolean isCurrent = resultSet.getBoolean("is_current");
            return new Ward(id, name, maxCount, freePlaces, isCurrent);
        } catch (SQLException e) {
            throw new IllegalStateException("ResultSet mapping failed", e);
        }
    }
}
