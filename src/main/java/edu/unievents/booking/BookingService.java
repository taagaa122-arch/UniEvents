package edu.unievents.booking;

import edu.unievents.core.*;
import edu.unievents.persistence.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {
    private final AccountRepository accounts;
    private final ActivityRepository activities;
    private final BookingRepository bookings;

    public BookingService(AccountRepository accounts, ActivityRepository activities, BookingRepository bookings) {
        this.accounts = accounts;
        this.activities = activities;
        this.bookings = bookings;
    }

    @Transactional
    public void register(String email, Long activityId) {
        Activity activity = activities.findForUpdate(activityId)
                .orElseThrow(() -> new BookingProblem("This activity is no longer available."));
        Account student = studentAccount(email);
        if (!LocalDateTime.of(activity.getActivityDate(), activity.getActivityTime()).isAfter(LocalDateTime.now())) {
            throw new BookingProblem("Registration is closed for this activity.");
        }
        if (bookings.existsByAccount_AccountIdAndActivity_ActivityId(student.getAccountId(), activityId)) {
            throw new BookingProblem("You are already registered for this activity.");
        }
        bookings.saveAndFlush(new Booking(student, activity, LocalDateTime.now()));
    }

    @Transactional(readOnly = true)
    public List<Booking> myBookings(String email) {
        return bookings.findStudentBookings(studentAccount(email).getAccountId());
    }

    private Account studentAccount(String email) {
        Account account = accounts.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BookingProblem("Student account not found."));
        if (account.getRole() != AccountRole.STUDENT) {
            throw new BookingProblem("Only student accounts can register.");
        }
        return account;
    }
}
