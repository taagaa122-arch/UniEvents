package edu.unievents.access;

import edu.unievents.core.*;
import edu.unievents.persistence.AccountRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:checks.properties")
@Transactional
class AccessCheck {
    @Autowired MockMvc mvc;
    @Autowired AccountRepository accounts;
    @Autowired PasswordEncoder encoder;

    @BeforeEach
    void createAccount() {
        accounts.saveAndFlush(new Account("Test Student", "login@unievents.invalid", encoder.encode("12345678"), AccountRole.STUDENT));
    }

    @Test
    void validLogin() throws Exception {
        mvc.perform(post("/signin").with(csrf()).param("email", "login@unievents.invalid").param("password", "12345678"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/"))
                .andExpect(authenticated().withRoles("STUDENT"));
    }

    @Test
    void invalidPassword() throws Exception {
        mvc.perform(post("/signin").with(csrf()).param("email", "login@unievents.invalid").param("password", "wrong"))
                .andExpect(redirectedUrl("/signin?error")).andExpect(unauthenticated());
    }

    @Test
    void studentCannotOpenStaffPage() throws Exception {
        mvc.perform(get("/organizer").with(user("login@unievents.invalid").roles("STUDENT")))
                .andExpect(status().isForbidden());
    }

    @Test
    void staffCannotRegisterAsStudent() throws Exception {
        mvc.perform(post("/bookings/1").with(user("staff@unievents.invalid").roles("STAFF")).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void anonymousUserMustSignIn() throws Exception {
        mvc.perform(get("/directory")).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/signin"));
    }

    @Test
    void passwordIsHashed() {
        String hash = accounts.findByEmailIgnoreCase("login@unievents.invalid").orElseThrow().getPasswordHash();
        assertNotEquals("12345678", hash);
        assertTrue(encoder.matches("12345678", hash));
    }

    @Test
    void missingCsrfIsRejected() throws Exception {
        mvc.perform(post("/organizer/new").with(user("staff@unievents.invalid").roles("STAFF")))
                .andExpect(status().isForbidden());
    }
}
