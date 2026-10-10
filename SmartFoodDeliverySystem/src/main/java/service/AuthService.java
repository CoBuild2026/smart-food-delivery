package service;

import domain.User;
import java.util.List;

public class AuthService {
	private List<User> users;

    public AuthService(List<User> users) {
        this.users = users;
    }

    public boolean login(String username, String password) {
        if (username == null || password == null) return false;
        
        for (User u : users) {
            if (u.getUsername().equals(username) && u.getPassword().equals(password)) {
                return true; 
            }
        }
        return false; 
    }
}
