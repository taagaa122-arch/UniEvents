package edu.unievents.persistence;

import edu.unievents.core.Activity;
import edu.unievents.core.ActivityType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface ActivityRepository extends JpaRepository<Activity, Long> {
    List<Activity> findAllByOrderByActivityDateAscActivityTimeAsc();

    @Query("""
        select a from Activity a
        where (a.activityDate > :day or (a.activityDate = :day and a.activityTime > :time))
          and (:type is null or a.type = :type)
          and lower(a.title) like lower(concat('%', :keyword, '%'))
        order by a.activityDate, a.activityTime, a.activityId
        """)
    List<Activity> findUpcoming(@Param("day") LocalDate day, @Param("time") LocalTime time,
                                @Param("type") ActivityType type, @Param("keyword") String keyword);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Activity a where a.activityId = :id")
    Optional<Activity> findForUpdate(@Param("id") Long id);
}
