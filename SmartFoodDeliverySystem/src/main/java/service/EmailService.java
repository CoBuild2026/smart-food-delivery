
package service;

import io.github.cdimascio.dotenv.Dotenv;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Handles sending emails using the Gmail SMTP server.
 */
public class EmailService {

    private static final Logger LOGGER =
            Logger.getLogger(EmailService.class.getName());

    private final String username;
    private final String password;

    public EmailService() {
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        this.username = dotenv.get("EMAIL_USERNAME");
        this.password = dotenv.get("EMAIL_PASSWORD");
    }

    public void sendEmail(String recipientEmail, String subject, String body) {
        if (username == null || password == null) {
            LOGGER.warning("Email credentials not found in environment variables.");
            return;
        }

        Properties prop = new Properties();
        prop.put("mail.smtp.auth", "true");
        prop.put("mail.smtp.starttls.enable", "true");
        prop.put("mail.smtp.host", "smtp.gmail.com");
        prop.put("mail.smtp.port", "587");

        Session session = Session.getInstance(prop, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(username));
            message.setRecipients(
                Message.RecipientType.TO,
                InternetAddress.parse(recipientEmail)
            );
            message.setSubject(subject);
            message.setText(body);

            Transport.send(message);
            LOGGER.info("Email sent successfully to " + recipientEmail);

        } catch (MessagingException e) {
            LOGGER.log(Level.SEVERE, "Failed to send email.", e);
        }
    }
}
