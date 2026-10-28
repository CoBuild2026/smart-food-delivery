package domain;
import java.time.LocalDateTime;

public class ScheduledOrder extends Order {
    private final LocalDateTime scheduledTime;

    public ScheduledOrder(User customer, LocalDateTime scheduledTime) {
        super(customer);
        this.scheduledTime = scheduledTime;
    }

    @Override
    public String getOrderType() { return "SCHEDULED"; }

    @Override
    public void validate(LocalDateTime now) {
        if (scheduledTime == null || !scheduledTime.isAfter(now)) {
            throw new IllegalArgumentException("Scheduled time must be in the future.");
        }
    }

    public LocalDateTime getScheduledTime() { return scheduledTime; }
}