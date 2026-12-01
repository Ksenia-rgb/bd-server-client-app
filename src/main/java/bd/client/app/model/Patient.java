package bd.client.app.model;

import java.util.LinkedHashMap;
import java.util.Map;

public record Patient(int id, String firstName, String lastName, String fatherName, int diagnosisId, int wardId) {
    Map<String, Object> map() {
        Map<String, Object> res = new LinkedHashMap<>(3);
        res.put("id", id);
        res.put("first_name", firstName);
        res.put("last_name", lastName);
        res.put("father_name", fatherName);
        res.put("diagnosis_id", diagnosisId);
        res.put("ward_id", wardId);
        return res;
    }
}
