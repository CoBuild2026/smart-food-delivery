# smart-food-delivery
Software Engineering course project
## Email Notifications

Order status changes, driver assignment, out-for-delivery and delivered events are sent as real emails via Gmail SMTP, using the Observer pattern (OrderService → OrderNotificationObserver → EmailNotificationService).

### Setup (only to run with real emails)

1. Enable 2-Step Verification on the sender Gmail account and create an *App Password* (Google Account → Security → App passwords).
2. Create a .env file in the project root (next to pom.xml):

   
   EMAIL_USERNAME=<sender gmail address>
   EMAIL_PASSWORD=<16-character App Password>
   TEST_RECIPIENT=<address that receives the emails>
   

3. Run Main .

.env is in .gitignore and must never be committed.

### Testing

Tests never send real emails and don't need .env: NotificationService and EmailService are mocked with Mockito.
