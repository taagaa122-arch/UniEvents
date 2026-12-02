package edu.unievents.organizer;

import edu.unievents.core.ActivityType;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/organizer")
public class OrganizerPages {
    private final OrganizerService organizer;

    public OrganizerPages(OrganizerService organizer) {
        this.organizer = organizer;
    }

    @ModelAttribute("types")
    public ActivityType[] types() { return ActivityType.values(); }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("activities", organizer.list());
        return "organizer/list";
    }

    @GetMapping("/new")
    public String newActivity(Model model) {
        model.addAttribute("form", new ActivityForm());
        return formPage(model, null);
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("form") ActivityForm form, BindingResult result,
                         Model model, RedirectAttributes flash) {
        if (result.hasErrors()) return formPage(model, null);
        organizer.create(form);
        flash.addFlashAttribute("message", "Activity added successfully.");
        return "redirect:/organizer";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("form", new ActivityForm(organizer.get(id)));
        return formPage(model, id);
    }

    @PostMapping("/edit/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") ActivityForm form,
                         BindingResult result, Model model, RedirectAttributes flash) {
        organizer.get(id);
        if (result.hasErrors()) return formPage(model, id);
        organizer.update(id, form);
        flash.addFlashAttribute("message", "Activity updated successfully.");
        return "redirect:/organizer";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes flash) {
        organizer.delete(id);
        flash.addFlashAttribute("message", "Activity and its registrations were removed.");
        return "redirect:/organizer";
    }

    private String formPage(Model model, Long id) {
        model.addAttribute("activityId", id);
        model.addAttribute("editing", id != null);
        model.addAttribute("formAction", id == null ? "/organizer/new" : "/organizer/edit/" + id);
        return "organizer/form";
    }
}
