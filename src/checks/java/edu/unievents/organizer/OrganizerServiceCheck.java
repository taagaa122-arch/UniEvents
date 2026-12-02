package edu.unievents.organizer;

import edu.unievents.core.*;
import edu.unievents.persistence.*;
import org.junit.jupiter.api.Test;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OrganizerServiceCheck {
    @Test
    void createTrimsTextAndSavesActivity() {
        ActivityRepository activities = mock(ActivityRepository.class);
        OrganizerService service = new OrganizerService(activities, mock(BookingRepository.class));
        when(activities.save(any(Activity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        ActivityForm form = new ActivityForm(new Activity(" Java ", ActivityType.COURSE, " Basics ",
                LocalDate.now().plusDays(1), LocalTime.NOON, " Lab "));
        Activity saved = service.create(form);
        assertEquals("Java", saved.getTitle());
        assertEquals("Basics", saved.getDescription());
        assertEquals("Lab", saved.getLocation());
        verify(activities).save(saved);
    }
}
