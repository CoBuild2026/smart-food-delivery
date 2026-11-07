package service;

import domain.User;
import repository.InMemoryUserRepository;
import repository.UserRepository;
import java.util.List;
import java.util.Optional;

public class AuthService {
    private final UserRepository userRepository;

    public AuthService(List<User> initialUsers) {
        this.userRepository = new InMemoryUserRepository();
        if (initialUsers != null) {
            for (User u : initialUsers) {
                userRepository.save(u);
            }
        }
    }

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public AuthService() {
        this.userRepository = new InMemoryUserRepository();
    }

    public void register(User user) {
        if (user != null && user.getUsername() != null) {
            userRepository.save(user);
        }
    }

    public User login(String username, String password) {
        if (username == null || password == null) {
            return null;
        }

        Optional<User> userOpt = userRepository.findByUsername(username);

        if (userOpt.isPresent()) {
            User u = userOpt.get();
            if (password.equals(u.getPassword())) {
                return u;
            }
        }

        return null;
    }
}