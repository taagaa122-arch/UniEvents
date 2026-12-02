package edu.unievents.directory;

import edu.unievents.core.*;
import edu.unievents.persistence.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:checks.properties")
@Transactional
@WithMockUser(username = "directory@unievents.invalid", roles = "STUDENT")
class DirectoryCheck {
    @Autowired MockMvc mvc;
    @Autowired ActivityRepository activities;
    @Autowired AccountRepository accounts;
    @Autowired ActivityDirectory directory;
    Long courseId;

    @BeforeEach
    void seed() {
        accounts.save(new Account("Student", "directory@unievents.invalid", "hash", AccountRole.STUDENT));
        courseId = activities.save(new Activity("Java training", ActivityType.COURSE, "Practice Java", LocalDate.now().plusDays(2), LocalTime.NOON, "Lab")).getActivityId();
        activities.save(new Activity("Java exhibition", ActivityType.EVENT, "Exhibition", LocalDate.now().plusDays(3), LocalTime.NOON, "Hall"));
        activities.save(new Activity("Old Java course", ActivityType.COURSE, "Past", LocalDate.now().minusDays(2), LocalTime.NOON, "Lab"));
    }

    @Test
    void keywordAndTypeFilterUpcomingActivities() {
        var results = directory.search("java", ActivityType.COURSE);
        assertEquals(1, results.size());
        assertEquals(courseId, results.get(0).getActivityId());
    }

    @Test
    void catalogRendersSearchResults() throws Exception {
        mvc.perform(get("/directory").param("keyword", "Java").param("type", "COURSE"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("Java training")))
                .andExpect(content().string(not(containsString("Old Java course"))))
                .andExpect(content().string(not(containsString("Java exhibition"))));
    }

    @Test
    void detailsPageRenders() throws Exception {
        mvc.perform(get("/directory/" + courseId)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Practice Java")));
    }

    @Test
    void apiReturnsOnlyActivityData() throws Exception {
        mvc.perform(get("/data/activities").param("type", "COURSE"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Java training"))
                .andExpect(jsonPath("$[0].passwordHash").doesNotExist());
        mvc.perform(get("/data/activities/" + courseId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.activityId").value(courseId.intValue()));
    }

    @Test
    void missingActivityAndInvalidFilterReturnErrors() throws Exception {
        mvc.perform(get("/data/activities/9999999")).andExpect(status().isNotFound());
        mvc.perform(get("/directory").param("type", "WRONG")).andExpect(status().isBadRequest());
    }
}
