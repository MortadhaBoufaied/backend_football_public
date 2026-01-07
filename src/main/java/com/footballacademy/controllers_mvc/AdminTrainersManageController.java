
package com.footballacademy.controllers_mvc;

import com.footballacademy.model.Trainer;
import com.footballacademy.model.User;
import com.footballacademy.repository.DivisionRepository;
import com.footballacademy.repository.TrainerRepository;
import com.footballacademy.repository.UserRepository;
import com.footballacademy.services.auth.AuthService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminTrainersManageController {

    private final AuthService authService;
    private final TrainerRepository trainerRepository;
    private final UserRepository userRepository;
    private final DivisionRepository divisionRepository;

    public AdminTrainersManageController(AuthService authService,
                                        TrainerRepository trainerRepository,
                                        UserRepository userRepository,
                                        DivisionRepository divisionRepository) {
        this.authService = authService;
        this.trainerRepository = trainerRepository;
        this.userRepository = userRepository;
        this.divisionRepository = divisionRepository;
    }

    @PostMapping("/trainers")
    public String create(@RequestParam String nom,
                         @RequestParam String email,
                         @RequestParam(required = false) String mdp,
                         @RequestParam(required = false) String speciality,
                         @RequestParam(required = false) String experience,
                         @RequestParam(required = false) String license,
                         @RequestParam(required = false) String notes,
                         @RequestParam(required = false) Long divisionId) {

        User u = new User();
        u.setNom(nom);
        u.setEmail(email);
        u.setMdp(mdp == null || mdp.isBlank() ? "trainer123" : mdp);
        u.setMainRole(User.UserRole.TRAINER);
        User created = authService.register(u);

        Trainer t = trainerRepository.findById(created.getId()).orElseThrow();
        t.setSpeciality(speciality);
        t.setExperience(experience);
        t.setLicense(license);
        t.setNotes(notes);
        if (divisionId != null) {
            t.setDivision(divisionRepository.findById(divisionId).orElse(null));
        }
        trainerRepository.save(t);
        return "redirect:/admin/view/trainers";
    }

    @PostMapping("/trainers/{id}")
    public String update(@PathVariable Long id,
                         @RequestParam String nom,
                         @RequestParam String email,
                         @RequestParam(required = false) String speciality,
                         @RequestParam(required = false) String experience,
                         @RequestParam(required = false) String license,
                         @RequestParam(required = false) String notes,
                         @RequestParam(required = false) Long divisionId) {

        Trainer t = trainerRepository.findById(id).orElseThrow();
        User u = userRepository.findById(id).orElseThrow();
        u.setNom(nom);
        u.setEmail(email);
        userRepository.save(u);

        t.setSpeciality(speciality);
        t.setExperience(experience);
        t.setLicense(license);
        t.setNotes(notes);
        t.setDivision(divisionId == null ? null : divisionRepository.findById(divisionId).orElse(null));
        trainerRepository.save(t);

        return "redirect:/admin/view/trainers";
    }

    @PostMapping("/trainers/{id}/delete")
    public String delete(@PathVariable Long id) {
        trainerRepository.deleteById(id);
        userRepository.deleteById(id);
        return "redirect:/admin/view/trainers";
    }
}
