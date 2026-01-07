
package com.footballacademy.controllers_mvc;

import com.footballacademy.security.UserPrincipal;
import com.footballacademy.services.trainer.TrainerService;
import com.footballacademy.repository.DivisionRepository;
import com.footballacademy.util.MediaUrlUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/view")
public class TrainersViewController {

    private final TrainerService trainerService;
    private final DivisionRepository divisionRepository;

    public TrainersViewController(TrainerService trainerService, DivisionRepository divisionRepository) {
        this.trainerService = trainerService;
        this.divisionRepository = divisionRepository;
    }

    @GetMapping("/trainers/new")
    public String create(@AuthenticationPrincipal UserPrincipal principal,
                         HttpServletRequest request,
                         Model model) {
        if (principal == null) return "redirect:/admin/view/auth/login";
        model.addAttribute("baseUrl", MediaUrlUtil.baseUrl(request));
        model.addAttribute("activeMenu", "trainers");
        model.addAttribute("pageTitle", "Add Trainer");
        model.addAttribute("user", principal.getUser());
        model.addAttribute("editId", null);
        model.addAttribute("trainerForm", null);
        model.addAttribute("divisions", divisionRepository.findAll());
        return "admin/trainers/form";
    }

    @GetMapping("/trainers/{id}/edit")
    public String edit(@PathVariable Long id,
                       @AuthenticationPrincipal UserPrincipal principal,
                       HttpServletRequest request,
                       Model model) {
        if (principal == null) return "redirect:/admin/view/auth/login";
        model.addAttribute("baseUrl", MediaUrlUtil.baseUrl(request));
        model.addAttribute("activeMenu", "trainers");
        model.addAttribute("pageTitle", "Edit Trainer");
        model.addAttribute("user", principal.getUser());
        model.addAttribute("editId", id);
        model.addAttribute("trainerForm", trainerService.getTrainerCombinedById(id));
        model.addAttribute("divisions", divisionRepository.findAll());
        return "admin/trainers/form";
    }
}
