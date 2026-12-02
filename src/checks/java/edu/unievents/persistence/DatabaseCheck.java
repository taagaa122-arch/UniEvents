package edu.unievents.persistence;

import edu.unievents.core.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.TestPropertySource;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@TestPropertySource(locations = "classpath:checks.properties")
class DatabaseCheck {
    @Autowired AccountRepository accounts;
    @Autowired ActivityRepository activities;
    @Autowired BookingRepository bookings;

    @Test
    void storesBookingWithBothForeignKeys() {
        Account account = accounts.save(new Account("Test Student", "db@unievents.invalid", "test-hash", AccountRole.STUDENT));
        Activity activity = activities.save(new Activity("Java course", ActivityType.COURSE, "Basics",
                LocalDate.now().plusDays(2), LocalTime.NOON, "Lab"));
        Booking booking = bookings.saveAndFlush(new Booking(account, activity, LocalDateTime.now()));
        assertNotNull(booking.getBookingId());
        assertTrue(bookings.existsByAccount_AccountIdAndActivity_ActivityId(account.getAccountId(), activity.getActivityId()));
        assertEquals("Java course", bookings.findStudentBookings(account.getAccountId()).get(0).getActivity().getTitle());
    }

    @Test
    void rejectsDuplicateEmail() {
        accounts.saveAndFlush(new Account("A", "same@unievents.invalid", "hash", AccountRole.STUDENT));
        assertThrows(DataIntegrityViolationException.class, () ->
                accounts.saveAndFlush(new Account("B", "same@unievents.invalid", "hash", AccountRole.STUDENT)));
    }

    @Test
    void rejectsDuplicateBookingInDatabase() {
        Account account = accounts.save(new Account("A", "unique@unievents.invalid", "hash", AccountRole.STUDENT));
        Activity activity = activities.save(new Activity("Course", ActivityType.COURSE, "Description",
                LocalDate.now().plusDays(1), LocalTime.NOON, "Lab"));
        bookings.saveAndFlush(new Booking(account, activity, LocalDateTime.now()));
        assertThrows(DataIntegrityViolationException.class, () ->
                bookings.saveAndFlush(new Booking(account, activity, LocalDateTime.now())));
    }
}
