package bd.client.app.model;

import java.util.LinkedHashMap;
import java.util.Map;

public record Ward(int id, String name, int maxCount) {
    Map<String, Object> map() {
        Map<String, Object> res = new LinkedHashMap<>(3);
        res.put("id", id());
        res.put("name", name());
        res.put("max_count", maxCount());
        return res;
    }
}
