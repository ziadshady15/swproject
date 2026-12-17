package model;

public class User {
    private String username;
    private String password;
    private String role;
    private String name;
    private String link;

    public User(String username, String password, String role, String name, String link) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.name = name;
        this.link = link;
    }

    public boolean checkpassword(String text) {
        return password.equals(text);
    }

    public String getusername() { return username; }
    public String getpassword() { return password; }
    public String getrole() { return role; }
    public String getname() { return name; }
    public String getlink() { return link; }

    public void setrole(String role) {
        this.role = role;
    }

    public String toString() {
        return username + " (" + role + ")";
    }
}
