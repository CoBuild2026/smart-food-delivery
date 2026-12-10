package service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.eq;

public class EmailNotificationServiceTest {

    private EmailService emailServiceMock;
    private EmailNotificationService emailNotificationService;

    @BeforeEach
    public void setUp() {
        emailServiceMock = mock(EmailService.class);
        emailNotificationService = new EmailNotificationService(emailServiceMock);
    }

    @Test
    public void testSendNotificationTriggersEmailService() {
        String recipient = "test@example.com";
        String message = "Your order status changed to CONFIRMED";

        emailNotificationService.sendNotification(recipient, message);

        verify(emailServiceMock).sendEmail(
            eq(recipient),
            eq("Smart Food Delivery Notification"),
            eq(message)
        );
    }
}