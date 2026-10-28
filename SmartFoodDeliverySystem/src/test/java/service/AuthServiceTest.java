package service;
import domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class AuthServiceTest {
	private AuthService authService;

    @BeforeEach
    void setUp() {
        List<User> users = new ArrayList<>();
        users.add(new User("customer1", "pass123", "CUSTOMER"));
        users.add(new User("manager1", "admin123", "MANAGER"));

        authService = new AuthService(users);
    }

    @Test
    void testValidLogin() {
        boolean result = authService.login("customer1", "pass123");
        assertTrue(result);
    }

    @Test
    void testInvalidPassword() {
        boolean result = authService.login("customer1", "wrongpass");
        assertFalse(result);
    }
    @Test
    void testValidManagerLogin() {
        boolean result = authService.login("manager1", "admin123");
        assertTrue(result);
    }
    @Test
    void testNonExistingUser() {
        boolean result = authService.login("unknownUser", "pass123");
        assertFalse(result);
    }

    @Test
    void testNullLogin() {
        assertFalse(authService.login(null, "pass123"));
        assertFalse(authService.login("customer1", null));
    }
}
