package bd.client.app.model;

public enum Role {
    USER, ADMIN;

    public boolean isAdmin() {
        return this == ADMIN;
    }
}
