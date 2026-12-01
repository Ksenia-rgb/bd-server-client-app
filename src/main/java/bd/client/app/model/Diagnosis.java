package bd.client.app.model;

import java.util.LinkedHashMap;
import java.util.Map;

public record Diagnosis(int id, String name) {
    Map<String, Object> map() {
        Map<String, Object> res = new LinkedHashMap<>(2);
        res.put("id", id());
        res.put("name", name());
        return res;
    }
}
