package edu.unievents.directory;

import edu.unievents.core.*;
import java.time.LocalDate;
import java.time.LocalTime;

public record ActivityResponse(Long activityId, String title, ActivityType type, String description,
                               LocalDate activityDate, LocalTime activityTime, String location) {
    public static ActivityResponse from(Activity activity) {
        return new ActivityResponse(activity.getActivityId(), activity.getTitle(), activity.getType(),
                activity.getDescription(), activity.getActivityDate(), activity.getActivityTime(), activity.getLocation());
    }
}
