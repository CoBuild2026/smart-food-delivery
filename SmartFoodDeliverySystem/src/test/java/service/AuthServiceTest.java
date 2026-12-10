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
        User result = authService.login("customer1", "pass123");
        assertNotNull(result);
        assertEquals("CUSTOMER", result.getRole());
    }

    @Test
    void testInvalidPassword() {
        assertNull(authService.login("customer1", "wrongpass"));
    }

    @Test
    void testValidManagerLogin() {
        User result = authService.login("manager1", "admin123");
        assertNotNull(result);
        assertEquals("MANAGER", result.getRole());
    }

    @Test
    void testNonExistingUser() {
        assertNull(authService.login("unknownUser", "pass123"));
    }

    @Test
    void testNullLogin() {
        assertNull(authService.login(null, "pass123"));
        assertNull(authService.login("customer1", null));
    }
}