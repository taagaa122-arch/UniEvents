package edu.unievents.core;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "activities")
public class Activity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "activity_id")
    private Long activityId;

    @Column(nullable = false, length = 120)
    private String title;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private ActivityType type;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(name = "activity_date", nullable = false)
    private LocalDate activityDate;

    @Column(name = "activity_time", nullable = false)
    private LocalTime activityTime;

    @Column(nullable = false, length = 150)
    private String location;

    protected Activity() { }

    public Activity(String title, ActivityType type, String description, LocalDate activityDate,
                    LocalTime activityTime, String location) {
        update(title, type, description, activityDate, activityTime, location);
    }

    public void update(String title, ActivityType type, String description, LocalDate activityDate,
                       LocalTime activityTime, String location) {
        this.title = title;
        this.type = type;
        this.description = description;
        this.activityDate = activityDate;
        this.activityTime = activityTime;
        this.location = location;
    }

    public Long getActivityId() { return activityId; }
    public String getTitle() { return title; }
    public ActivityType getType() { return type; }
    public String getDescription() { return description; }
    public LocalDate getActivityDate() { return activityDate; }
    public LocalTime getActivityTime() { return activityTime; }
    public String getLocation() { return location; }
}
