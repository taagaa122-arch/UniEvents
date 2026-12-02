package edu.unievents.core;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings", uniqueConstraints = @UniqueConstraint(
        name = "uq_bookings_account_activity", columnNames = {"account_id", "activity_id"}))
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "booking_id")
    private Long bookingId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "activity_id", nullable = false)
    private Activity activity;

    @Column(name = "registered_at", nullable = false)
    private LocalDateTime registeredAt;

    protected Booking() { }

    public Booking(Account account, Activity activity, LocalDateTime registeredAt) {
        this.account = account;
        this.activity = activity;
        this.registeredAt = registeredAt;
    }

    public Long getBookingId() { return bookingId; }
    public Account getAccount() { return account; }
    public Activity getActivity() { return activity; }
    public LocalDateTime getRegisteredAt() { return registeredAt; }
}
