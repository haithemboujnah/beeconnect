package pfe.smarthive.model;

import java.util.List;

public class LoginResponse {
    private List<User> user;
    private String token;

    public List<User> getUser() {
        return user;
    }

    public void setUser(List<User> user) {
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}