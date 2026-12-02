package edu.unievents.booking;

import edu.unievents.core.*;
import edu.unievents.persistence.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:checks.properties")
@Transactional
class StudentWorkflowCheck {
    @Autowired MockMvc mvc;
    @Autowired AccountRepository accounts;
    @Autowired ActivityRepository activities;
    @Autowired BookingRepository bookings;
    @Autowired PasswordEncoder encoder;
    Long activityId;
    Long pastId;
    Account student;
    Account other;

    @BeforeEach
    void seed() {
        student = accounts.save(new Account("Sara", "workflow@unievents.invalid", encoder.encode("12345678"), AccountRole.STUDENT));
        other = accounts.save(new Account("Noura", "other@unievents.invalid", encoder.encode("12345678"), AccountRole.STUDENT));
        activityId = activities.save(new Activity("Database workshop", ActivityType.COURSE, "SQL practice", LocalDate.now().plusDays(2), LocalTime.NOON, "Lab")).getActivityId();
        pastId = activities.save(new Activity("Old workshop", ActivityType.COURSE, "Past", LocalDate.now().minusDays(1), LocalTime.NOON, "Lab")).getActivityId();
    }

    @Test
    void studentSignsInSearchesRegistersAndViewsOwnRegistration() throws Exception {
        MockHttpSession session = (MockHttpSession) mvc.perform(post("/signin").with(csrf())
                .param("email", student.getEmail()).param("password", "12345678"))
                .andExpect(redirectedUrl("/")).andExpect(authenticated()).andReturn().getRequest().getSession(false);
        assertNotNull(session);
        mvc.perform(get("/").session(session)).andExpect(redirectedUrl("/directory"));
        mvc.perform(get("/directory").session(session).param("keyword", "Database"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("Database workshop")));
        mvc.perform(get("/directory/" + activityId).session(session)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Register for activity")));
        mvc.perform(post("/bookings/" + activityId).session(session).with(csrf()))
                .andExpect(redirectedUrl("/directory/" + activityId)).andExpect(flash().attributeExists("message"));
        mvc.perform(get("/bookings").session(session)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Database workshop")));
        assertTrue(bookings.existsByAccount_AccountIdAndActivity_ActivityId(student.getAccountId(), activityId));
        mvc.perform(post("/bookings/" + activityId).session(session).with(csrf()))
                .andExpect(flash().attributeExists("error"));
        assertEquals(1, bookings.findStudentBookings(student.getAccountId()).size());
        mvc.perform(post("/signout").session(session).with(csrf())).andExpect(redirectedUrl("/signin?logout"));
    }

    @Test
    void registrationListIsPrivate() throws Exception {
        Activity activity = activities.findById(activityId).orElseThrow();
        bookings.saveAndFlush(new Booking(student, activity, LocalDateTime.now()));
        mvc.perform(get("/bookings").with(user(other.getEmail()).roles("STUDENT")))
                .andExpect(status().isOk()).andExpect(content().string(not(containsString("Database workshop"))));
    }

    @Test
    void rejectsPastAndMissingActivities() throws Exception {
        mvc.perform(post("/bookings/" + pastId).with(user(student.getEmail()).roles("STUDENT")).with(csrf()))
                .andExpect(flash().attributeExists("error"));
        mvc.perform(post("/bookings/9999999").with(user(student.getEmail()).roles("STUDENT")).with(csrf()))
                .andExpect(redirectedUrl("/directory")).andExpect(flash().attributeExists("error"));
        assertTrue(bookings.findStudentBookings(student.getAccountId()).isEmpty());
    }
}
