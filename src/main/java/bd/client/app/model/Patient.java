package bd.client.app.model;

import java.util.LinkedHashMap;
import java.util.Map;

public record Patient(int id, String firstName, String lastName, String fatherName, int diagnosisId, int wardId) {}
