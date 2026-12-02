package edu.unievents.booking;

import edu.unievents.core.*;
import edu.unievents.persistence.*;
import org.junit.jupiter.api.*;
import java.time.*;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

class BookingServiceCheck {
    AccountRepository accounts;
    ActivityRepository activities;
    BookingRepository bookings;
    BookingService service;
    Account student;

    @BeforeEach
    void setup() {
        accounts = mock(AccountRepository.class);
        activities = mock(ActivityRepository.class);
        bookings = mock(BookingRepository.class);
        service = new BookingService(accounts, activities, bookings);
        student = mock(Account.class);
        when(student.getAccountId()).thenReturn(2L);
        when(student.getRole()).thenReturn(AccountRole.STUDENT);
        when(accounts.findByEmailIgnoreCase("s@unievents.invalid")).thenReturn(Optional.of(student));
    }

    Activity activity(LocalDate date) {
        return new Activity("Workshop", ActivityType.COURSE, "Practice", date, LocalTime.NOON, "Lab");
    }

    @Test
    void registersForFutureActivity() {
        when(activities.findForUpdate(1L)).thenReturn(Optional.of(activity(LocalDate.now().plusDays(1))));
        service.register("s@unievents.invalid", 1L);
        verify(bookings).saveAndFlush(any(Booking.class));
    }

    @Test
    void rejectsDuplicateRegistration() {
        when(activities.findForUpdate(1L)).thenReturn(Optional.of(activity(LocalDate.now().plusDays(1))));
        when(bookings.existsByAccount_AccountIdAndActivity_ActivityId(2L, 1L)).thenReturn(true);
        assertThrows(BookingProblem.class, () -> service.register("s@unievents.invalid", 1L));
        verify(bookings, never()).saveAndFlush(any(Booking.class));
    }

    @Test
    void rejectsPastActivity() {
        when(activities.findForUpdate(1L)).thenReturn(Optional.of(activity(LocalDate.now().minusDays(1))));
        assertThrows(BookingProblem.class, () -> service.register("s@unievents.invalid", 1L));
        verify(bookings, never()).saveAndFlush(any(Booking.class));
    }

    @Test
    void rejectsMissingActivity() {
        when(activities.findForUpdate(1L)).thenReturn(Optional.empty());
        assertThrows(BookingProblem.class, () -> service.register("s@unievents.invalid", 1L));
    }

    @Test
    void rejectsStaffAccount() {
        when(student.getRole()).thenReturn(AccountRole.STAFF);
        when(activities.findForUpdate(1L)).thenReturn(Optional.of(activity(LocalDate.now().plusDays(1))));
        assertThrows(BookingProblem.class, () -> service.register("s@unievents.invalid", 1L));
        verifyNoInteractions(bookings);
    }
}
