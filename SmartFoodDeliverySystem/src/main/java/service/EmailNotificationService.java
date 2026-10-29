package service;

public class EmailNotificationService implements NotificationService {
    private EmailService emailService;

    public EmailNotificationService(EmailService emailService) {
        this.emailService = emailService;
    }

    @Override
    public void sendNotification(String recipient, String message) {
        emailService.sendEmail(recipient, "Smart Food Delivery Notification", message);
    }
}