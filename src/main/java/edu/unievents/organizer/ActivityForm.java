package edu.unievents.organizer;

import edu.unievents.core.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.*;

public class ActivityForm {
    @NotBlank(message = "Enter an activity title.")
    @Size(max = 120, message = "Use at most 120 characters.")
    private String title;
    @NotNull(message = "Choose an activity type.")
    private ActivityType type;
    @NotBlank(message = "Enter a description.")
    @Size(max = 2000, message = "Use at most 2000 characters.")
    private String description;
    @NotNull(message = "Enter a date.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate activityDate;
    @NotNull(message = "Enter a time.")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime activityTime;
    @NotBlank(message = "Enter a location.")
    @Size(max = 150, message = "Use at most 150 characters.")
    private String location;

    public ActivityForm() { }

    public ActivityForm(Activity activity) {
        title = activity.getTitle();
        type = activity.getType();
        description = activity.getDescription();
        activityDate = activity.getActivityDate();
        activityTime = activity.getActivityTime();
        location = activity.getLocation();
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public ActivityType getType() { return type; }
    public void setType(ActivityType type) { this.type = type; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getActivityDate() { return activityDate; }
    public void setActivityDate(LocalDate activityDate) { this.activityDate = activityDate; }
    public LocalTime getActivityTime() { return activityTime; }
    public void setActivityTime(LocalTime activityTime) { this.activityTime = activityTime; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
}
