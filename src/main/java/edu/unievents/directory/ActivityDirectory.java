package edu.unievents.directory;

import edu.unievents.core.*;
import edu.unievents.persistence.ActivityRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ActivityDirectory {
    private final ActivityRepository activities;

    public ActivityDirectory(ActivityRepository activities) {
        this.activities = activities;
    }

    public List<Activity> search(String keyword, ActivityType type) {
        LocalDateTime now = LocalDateTime.now();
        return activities.findUpcoming(now.toLocalDate(), now.toLocalTime(), type, keyword == null ? "" : keyword.trim());
    }

    public Activity details(Long id) {
        return activities.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public boolean isUpcoming(Activity activity) {
        return LocalDateTime.of(activity.getActivityDate(), activity.getActivityTime()).isAfter(LocalDateTime.now());
    }
}
