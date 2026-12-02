package edu.unievents.booking;

import edu.unievents.persistence.ActivityRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;

@Controller
@RequestMapping("/bookings")
public class BookingPages {
    private final BookingService service;
    private final ActivityRepository activities;

    public BookingPages(BookingService service, ActivityRepository activities) {
        this.service = service;
        this.activities = activities;
    }

    @GetMapping
    public String list(Principal principal, Model model) {
        model.addAttribute("bookings", service.myBookings(principal.getName()));
        return "booking/list";
    }

    @PostMapping("/{id}")
    public String register(@PathVariable Long id, Principal principal, RedirectAttributes flash) {
        try {
            service.register(principal.getName(), id);
            flash.addFlashAttribute("message", "Your registration was saved.");
        } catch (BookingProblem problem) {
            flash.addFlashAttribute("error", problem.getMessage());
        } catch (DataIntegrityViolationException problem) {
            flash.addFlashAttribute("error", "Registration could not be saved. It may already exist.");
        }
        return activities.existsById(id) ? "redirect:/directory/" + id : "redirect:/directory";
    }
}
