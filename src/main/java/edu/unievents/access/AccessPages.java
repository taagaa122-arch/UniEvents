package edu.unievents.access;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class AccessPages {
    @GetMapping("/signin")
    public String signIn() {
        return "access/signin";
    }

    @GetMapping("/")
    public String home(Authentication authentication) {
        boolean staff = authentication.getAuthorities().stream()
                .anyMatch(role -> role.getAuthority().equals("ROLE_STAFF"));
        return staff ? "redirect:/organizer" : "redirect:/directory";
    }

    @RequestMapping("/forbidden")
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String forbidden() {
        return "access/forbidden";
    }
}
