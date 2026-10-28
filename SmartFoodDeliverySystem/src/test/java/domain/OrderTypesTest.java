package domain;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import service.DateTimeService;

class OrderTypesTest {

    private User createCustomer() {
        return new User("ali", "pw", "CUSTOMER");
    }

    @Test
    void standardOrderHasNoExtraFee() {
        Order o = new StandardOrder(createCustomer());

        assertEquals(0.0, o.calculateExtraFee());
        assertEquals("STANDARD", o.getOrderType());
    }

    @Test
    void expressOrderAddsExtraFeeToFinalTotal() {
        Order o = new ExpressOrder(createCustomer());
        o.setDeliveryFee(2.0);

        assertEquals(5.0, o.calculateExtraFee());
        assertEquals(7.0, o.getFinalTotal());
        assertEquals("EXPRESS", o.getOrderType());
    }

    @Test
    void scheduledOrderInPastIsRejected() {
        DateTimeService clock = mock(DateTimeService.class);
        when(clock.now()).thenReturn(LocalDateTime.of(2026, 1, 1, 12, 0));

        Order o = new ScheduledOrder(createCustomer(), LocalDateTime.of(2026, 1, 1, 10, 0));

        assertThrows(IllegalArgumentException.class, () -> o.validate(clock.now()));
    }

    @Test
    void scheduledOrderWithNullTimeIsRejected() {
        DateTimeService clock = mock(DateTimeService.class);
        when(clock.now()).thenReturn(LocalDateTime.of(2026, 1, 1, 12, 0));

        Order o = new ScheduledOrder(createCustomer(), null);

        assertThrows(IllegalArgumentException.class, () -> o.validate(clock.now()));
    }

    @Test
    void scheduledOrderInFutureIsAccepted() {
        DateTimeService clock = mock(DateTimeService.class);
        when(clock.now()).thenReturn(LocalDateTime.of(2026, 1, 1, 12, 0));

        Order o = new ScheduledOrder(createCustomer(), LocalDateTime.of(2026, 1, 1, 18, 0));

        assertDoesNotThrow(() -> o.validate(clock.now()));
        assertEquals("SCHEDULED", o.getOrderType());
    }
}