package edu.unievents.directory;

import edu.unievents.core.ActivityType;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/data/activities")
public class ActivityData {
    private final ActivityDirectory directory;

    public ActivityData(ActivityDirectory directory) {
        this.directory = directory;
    }

    @GetMapping
    public List<ActivityResponse> activities(@RequestParam(defaultValue = "") String keyword,
                                             @RequestParam(required = false) ActivityType type) {
        return directory.search(keyword, type).stream().map(ActivityResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ActivityResponse activity(@PathVariable Long id) {
        return ActivityResponse.from(directory.details(id));
    }
}
