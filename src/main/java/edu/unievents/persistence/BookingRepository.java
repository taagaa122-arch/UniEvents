package edu.unievents.persistence;

import edu.unievents.core.Booking;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    boolean existsByAccount_AccountIdAndActivity_ActivityId(Long accountId, Long activityId);

    @Query("select b from Booking b join fetch b.activity where b.account.accountId = :id order by b.registeredAt desc")
    List<Booking> findStudentBookings(@Param("id") Long accountId);

    void deleteByActivity_ActivityId(Long activityId);
}
