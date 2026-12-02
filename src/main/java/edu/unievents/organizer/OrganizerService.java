package edu.unievents.organizer;

import edu.unievents.core.Activity;
import edu.unievents.persistence.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.List;

@Service
public class OrganizerService {
    private final ActivityRepository activities;
    private final BookingRepository bookings;

    public OrganizerService(ActivityRepository activities, BookingRepository bookings) {
        this.activities = activities;
        this.bookings = bookings;
    }

    public List<Activity> list() {
        return activities.findAllByOrderByActivityDateAscActivityTimeAsc();
    }

    public Activity get(Long id) {
        return activities.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional
    public Activity create(ActivityForm form) {
        return activities.save(new Activity(form.getTitle().trim(), form.getType(), form.getDescription().trim(),
                form.getActivityDate(), form.getActivityTime(), form.getLocation().trim()));
    }

    @Transactional
    public void update(Long id, ActivityForm form) {
        Activity activity = lockActivity(id);
        activity.update(form.getTitle().trim(), form.getType(), form.getDescription().trim(),
                form.getActivityDate(), form.getActivityTime(), form.getLocation().trim());
    }

    @Transactional
    public void delete(Long id) {
        Activity activity = lockActivity(id);
        bookings.deleteByActivity_ActivityId(id);
        bookings.flush();
        activities.delete(activity);
    }

    private Activity lockActivity(Long id) {
        return activities.findForUpdate(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
