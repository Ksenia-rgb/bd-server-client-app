package bd.client.app.model;

import java.util.LinkedHashMap;
import java.util.Map;

public record Ward(int id, String name, int maxCount, int freePlaces, boolean isCurrent) {
    @Override
    public String toString() {
        String suffix = isCurrent ? " (selected)" : "";
        return id + ". " + name + ": " + freePlaces + " / " + maxCount + suffix;
    }
}
