# Smart Food Delivery System

A Java-based food delivery management system developed as a Software Engineering course project.

## Project Overview

Smart Food Delivery System is designed to manage food orders, process payments, handle order status updates, and send email notifications.

## Main Features

- Customer and manager login.
- Food order management.
- Order status updates and tracking.
- Cash payment processing.
- Email notifications for important order events.

## Technologies Used

- Java 17
- Maven
- JUnit and Mockito
- Git and GitHub
- GitHub Actions
- SonarCloud
- Gmail SMTP

## Design Patterns

The project uses the **Observer Pattern** for email notifications. `OrderService` notifies `OrderNotificationObserver` about important order events, which are handled by `EmailNotificationService`.

## Getting Started

### Prerequisites
- JDK 17
- Apache Maven

### Clone the Repository

```bash
git clone <repository-url>
cd SmartFoodDeliverySystem
```

### Build and Run

```bash
mvn clean package
```

Run the `ui.Main` class from your IDE.

## Testing

The project uses JUnit for unit testing and Mockito for mocking dependencies.

Run tests using:

```bash
mvn test
```

Tests do not send real emails and do not require email credentials.

## Email Notifications

Order status changes, driver assignment, out-for-delivery and delivered events are sent as real emails via Gmail SMTP, using the Observer pattern.

### Setup (only to run with real emails)

1. Enable 2-Step Verification on the sender Gmail account and create an App Password.
2. Create a `.env` file in the project root (next to `pom.xml`):

```env
EMAIL_USERNAME=<sender gmail address>
EMAIL_PASSWORD=<16-character App Password>
TEST_RECIPIENT=<address that receives the emails>
```

3. Run `Main`.

**Note:** The `.env` file is included in `.gitignore` and must never be committed.

## Continuous Integration and Code Quality

GitHub Actions is used to automate the build and testing process. SonarCloud analyzes code quality, including coverage, duplication, security, reliability, and maintainability.

## Team Members

- Sujood Daghlas
- Jana Yaseen

**Software Engineering Course Project**
