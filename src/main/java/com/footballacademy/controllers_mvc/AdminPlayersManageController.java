package com.footballacademy.controllers_mvc;

import com.footballacademy.model.Division;
import com.footballacademy.model.Player;
import com.footballacademy.model.User;
import com.footballacademy.repository.DivisionRepository;
import com.footballacademy.repository.PlayerRepository;
import com.footballacademy.repository.TrainerRepository;
import com.footballacademy.security.UserPrincipal;
import com.footballacademy.services.auth.AuthService;
import com.footballacademy.services.player.PlayerService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class AdminPlayersManageController {

    private final AuthService authService;
    private final PlayerRepository playerRepository;
    private final PlayerService playerService;
    private final DivisionRepository divisionRepository;
    private final TrainerRepository trainerRepository;

    public AdminPlayersManageController(AuthService authService,
                                       PlayerRepository playerRepository,
                                       PlayerService playerService,
                                       DivisionRepository divisionRepository,
                                       TrainerRepository trainerRepository) {
        this.authService = authService;
        this.playerRepository = playerRepository;
        this.playerService = playerService;
        this.divisionRepository = divisionRepository;
        this.trainerRepository = trainerRepository;
    }

    /**
     * Create a new PLAYER (User + Player). Password is set to a default value.
     * If the logged-in user is a trainer (or admin who is also a trainer) and has a division,
     * the player is assigned to that division automatically.
     */
    @PostMapping("/admin/players")
    public String createPlayer(@ModelAttribute Player player,
                               @RequestParam(value = "divisionId", required = false) Long divisionId,
                               @AuthenticationPrincipal UserPrincipal principal,
                               HttpServletRequest request) {
        // create the User using AuthService
        User u = player.getUser();
        if (u == null) {
            u = new User();
            player.setUser(u);
        }
        // default password
        if (u.getMdp() == null || u.getMdp().isBlank()) {
            u.setMdp("player123");
        }
        u.setMainRole(User.UserRole.PLAYER);
        User created = authService.register(u);

        // fetch created player entity
        Player createdPlayer = playerRepository.findById(created.getId()).orElseThrow();

        // copy extra fields from the submitted form
        createdPlayer.setAge(player.getAge());
        createdPlayer.setPosition(player.getPosition());
        createdPlayer.setNationality(player.getNationality());
        createdPlayer.setPhone(player.getPhone());
        createdPlayer.setImageUrl(player.getImageUrl());
        createdPlayer.setPaid(player.isPaid());
        createdPlayer.setHeight(player.getHeight());
        createdPlayer.setWeight(player.getWeight());

        // decide division
        Long forcedDiv = null;
        if (principal != null) {
            try {
                var trainerOpt = trainerRepository.findById(principal.getUser().getId());
                if (trainerOpt.isPresent() && trainerOpt.get().getDivision() != null) {
                    forcedDiv = trainerOpt.get().getDivision().getId();
                }
            } catch (Exception ignored) {}
        }
        Long effectiveDiv = forcedDiv != null ? forcedDiv : divisionId;
        if (effectiveDiv != null) {
            Division d = divisionRepository.findById(effectiveDiv).orElse(null);
            createdPlayer.setDivision(d);
        }

        playerRepository.save(createdPlayer);
        return "redirect:/admin/view/players";
    }

    /** Update an existing player. */
    @PostMapping("/admin/players/{id}")
    public String updatePlayer(@PathVariable Long id,
                               @ModelAttribute Player player,
                               @RequestParam(value = "divisionId", required = false) Long divisionId,
                               @AuthenticationPrincipal UserPrincipal principal) {
        Player existing = playerService.getPlayerById(id);

        // Update user fields
        if (existing.getUser() != null && player.getUser() != null) {
            existing.getUser().setNom(player.getUser().getNom());
            existing.getUser().setEmail(player.getUser().getEmail());
        }

        // Update player fields
        existing.setAge(player.getAge());
        existing.setPosition(player.getPosition());
        existing.setNationality(player.getNationality());
        existing.setPhone(player.getPhone());
        existing.setImageUrl(player.getImageUrl());
        existing.setPaid(player.isPaid());
        existing.setHeight(player.getHeight());
        existing.setWeight(player.getWeight());

        // division: if principal has division force it, else use form selection
        Long forcedDiv = null;
        if (principal != null) {
            try {
                var trainerOpt = trainerRepository.findById(principal.getUser().getId());
                if (trainerOpt.isPresent() && trainerOpt.get().getDivision() != null) {
                    forcedDiv = trainerOpt.get().getDivision().getId();
                }
            } catch (Exception ignored) {}
        }
        Long effectiveDiv = forcedDiv != null ? forcedDiv : divisionId;
        if (effectiveDiv == null) {
            existing.setDivision(null);
        } else {
            Division d = divisionRepository.findById(effectiveDiv).orElse(null);
            existing.setDivision(d);
        }

        playerRepository.save(existing);
        return "redirect:/admin/view/players";
    }
}





