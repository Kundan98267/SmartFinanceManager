package model;

public class User {
    private String username;
    private String password;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }

    @Override
    public String toString() { return username + "," + password; }

    public static User fromString(String line) {
        String[] p = line.split(",");
        if (p.length < 2) return null;
        return new User(p[0], p[1]);
    }
}
