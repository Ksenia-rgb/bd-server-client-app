package bd.client.app.service;

import bd.client.app.dao.WardDao;
import bd.client.app.exceptions.DataAccessException;
import bd.client.app.exceptions.ValidationException;
import bd.client.app.infrastructure.ConnectionManager;
import bd.client.app.model.UserSession;
import bd.client.app.model.Ward;
import bd.client.app.model.WardOccupancy;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class WardService {
    private final ConnectionManager connectionManager;

    public WardService(UserSession session) {
        this.connectionManager = session.connectionManager();
    }

    public List<Ward> getAvailableWards(int diagnosisId, int currentWardId, int patientId) {
        if (diagnosisId <= 0) {
            throw new ValidationException("Diagnosis is not selected");
        }
        try (Connection connection = connectionManager.getConnection()) {
            return WardDao.findAvailable(connection, diagnosisId, currentWardId, patientId);
        } catch (SQLException | RuntimeException e) {
            throw new DataAccessException("Connection with DB failed", e);
        }
    }

    public List<WardOccupancy> getOccupancy() {
        try (Connection connection = connectionManager.getConnection()) {
            return WardDao.getOccupancy(connection);
        } catch (SQLException e) {
            throw new DataAccessException("Connection with DB failed", e);
        }
    }
}
