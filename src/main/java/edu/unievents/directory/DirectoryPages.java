package edu.unievents.directory;

import edu.unievents.core.*;
import edu.unievents.persistence.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;

@Controller
@RequestMapping("/directory")
public class DirectoryPages {
    private final ActivityDirectory directory;
    private final AccountRepository accounts;
    private final BookingRepository bookings;

    public DirectoryPages(ActivityDirectory directory, AccountRepository accounts, BookingRepository bookings) {
        this.directory = directory;
        this.accounts = accounts;
        this.bookings = bookings;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String keyword,
                       @RequestParam(required = false) ActivityType type, Model model) {
        model.addAttribute("activities", directory.search(keyword, type));
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedType", type);
        model.addAttribute("types", ActivityType.values());
        return "directory/list";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Principal principal, Model model) {
        Activity activity = directory.details(id);
        Long accountId = accounts.findByEmailIgnoreCase(principal.getName()).orElseThrow().getAccountId();
        model.addAttribute("activity", activity);
        model.addAttribute("upcoming", directory.isUpcoming(activity));
        model.addAttribute("booked", bookings.existsByAccount_AccountIdAndActivity_ActivityId(accountId, id));
        return "directory/details";
    }
}
