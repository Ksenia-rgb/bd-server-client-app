package bd.client.app.model;

import java.util.List;

public record Page<T>(List<T> items, int total) {}
