package bd.client.app.service;

import bd.client.app.dao.DiagnosisDao;
import bd.client.app.exceptions.DataAccessException;
import bd.client.app.infrastructure.ConnectionManager;
import bd.client.app.model.Diagnosis;
import bd.client.app.model.UserSession;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class DiagnosisService {
    UserSession session;

    public DiagnosisService(UserSession session) {
        this.session = session;
    }

    public List<Diagnosis> findAll() {
        try (Connection connection = ConnectionManager.getConnection(session.role())) {
            return DiagnosisDao.findAll(connection);
        } catch (SQLException | RuntimeException e) {
            throw new DataAccessException("Connection with DB failed", e);
        }
    }
}
