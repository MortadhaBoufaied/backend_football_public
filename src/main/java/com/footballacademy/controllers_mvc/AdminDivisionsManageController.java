
package com.footballacademy.controllers_mvc;

import com.footballacademy.model.Division;
import com.footballacademy.services.division.DivisionService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminDivisionsManageController {

    private final DivisionService divisionService;

    public AdminDivisionsManageController(DivisionService divisionService) {
        this.divisionService = divisionService;
    }

    @PostMapping("/divisions")
    public String create(@ModelAttribute Division division) {
        divisionService.createDivision(division);
        return "redirect:/admin/view/divisions";
    }

    @PostMapping("/divisions/{id}")
    public String update(@PathVariable Long id, @ModelAttribute Division division) {
        divisionService.updateDivision(id, division);
        return "redirect:/admin/view/divisions";
    }

    @PostMapping("/divisions/{id}/delete")
    public String delete(@PathVariable Long id) {
        divisionService.deleteDivision(id);
        return "redirect:/admin/view/divisions";
    }
}
