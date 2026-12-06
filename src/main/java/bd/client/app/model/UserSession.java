package bd.client.app.model;

import bd.client.app.infrastructure.ConnectionManager;

public record UserSession(AppUser appUser, Role role, ConnectionManager connectionManager) {}
