
package com.footballacademy.controllers_mvc;

import com.footballacademy.model.Activity;
import com.footballacademy.services.activity.ActivityService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminActivitiesManageController {

    private final ActivityService activityService;

    public AdminActivitiesManageController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @PostMapping("/activities")
    public String create(@ModelAttribute Activity activity) {
        activityService.createActivity(activity);
        return "redirect:/admin/view/activities";
    }

    @PostMapping("/activities/{id}")
    public String update(@PathVariable Long id, @ModelAttribute Activity activity) {
        activityService.updateActivity(id, activity);
        return "redirect:/admin/view/activities";
    }

    @PostMapping("/activities/{id}/delete")
    public String delete(@PathVariable Long id) {
        activityService.deleteActivity(id);
        return "redirect:/admin/view/activities";
    }
}
