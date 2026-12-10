package bd.client.app.model;

public record AppUser(int id, String login, String loginHash, String passwordHash, Role role, boolean isActive) {
    public static  AppUser newUser(String login, String loginHash, String passwordHash, Role role) {
        return new AppUser(0, login, loginHash, passwordHash, role, true);
    }
}
