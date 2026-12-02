package edu.unievents.organizer;

import edu.unievents.core.*;
import edu.unievents.persistence.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:checks.properties")
@Transactional
@WithMockUser(roles = "STAFF")
class OrganizerWebCheck {
    @Autowired MockMvc mvc;
    @Autowired ActivityRepository activities;
    @Autowired AccountRepository accounts;
    @Autowired BookingRepository bookings;

    @Test
    void createAndEditActivity() throws Exception {
        mvc.perform(post("/organizer/new").with(csrf()).param("title", "Web workshop")
                .param("type", "COURSE").param("description", "Practice HTML")
                .param("activityDate", LocalDate.now().plusDays(3).toString()).param("activityTime", "10:00")
                .param("location", "Lab 1")).andExpect(redirectedUrl("/organizer"));
        Activity activity = activities.findAll().stream().filter(a -> a.getTitle().equals("Web workshop")).findFirst().orElseThrow();
        mvc.perform(get("/organizer/edit/" + activity.getActivityId())).andExpect(status().isOk());
        mvc.perform(post("/organizer/edit/" + activity.getActivityId()).with(csrf()).param("title", "Updated workshop")
                .param("type", "EVENT").param("description", "Updated details")
                .param("activityDate", LocalDate.now().plusDays(4).toString()).param("activityTime", "11:00")
                .param("location", "Hall")).andExpect(redirectedUrl("/organizer"));
        assertEquals("Updated workshop", activities.findById(activity.getActivityId()).orElseThrow().getTitle());
    }

    @Test
    void invalidInputIsNotSaved() throws Exception {
        long before = activities.count();
        mvc.perform(post("/organizer/new").with(csrf()).param("title", " ").param("type", "INVALID")
                .param("activityDate", "wrong-date"))
                .andExpect(status().isOk()).andExpect(view().name("organizer/form"))
                .andExpect(model().attributeHasFieldErrors("form", "title", "type", "description", "activityDate", "activityTime", "location"));
        assertEquals(before, activities.count());
    }

    @Test
    void deletionRemovesRelatedBookings() throws Exception {
        Activity activity = activities.saveAndFlush(new Activity("Event", ActivityType.EVENT, "Description", LocalDate.now().plusDays(1), LocalTime.NOON, "Hall"));
        Account student = accounts.saveAndFlush(new Account("Student", "delete@unievents.invalid", "hash", AccountRole.STUDENT));
        bookings.saveAndFlush(new Booking(student, activity, LocalDateTime.now()));
        mvc.perform(post("/organizer/delete/" + activity.getActivityId()).with(csrf())).andExpect(redirectedUrl("/organizer"));
        activities.flush();
        assertFalse(activities.existsById(activity.getActivityId()));
        assertFalse(bookings.existsByAccount_AccountIdAndActivity_ActivityId(student.getAccountId(), activity.getActivityId()));
    }

    @Test
    void missingActivityReturnsNotFound() throws Exception {
        mvc.perform(get("/organizer/edit/9999999")).andExpect(status().isNotFound());
    }
}
