package com.footballacademy.controllers_mvc;

import com.footballacademy.security.UserPrincipal;
import com.footballacademy.services.player.PlayerService;
import com.footballacademy.util.MediaUrlUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import com.footballacademy.model.Player;
import com.footballacademy.model.User;
import com.footballacademy.repository.DivisionRepository;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
@RequestMapping("/admin/view")
public class PlayersViewController {

 private final PlayerService playerService;
 private final DivisionRepository divisionRepository;

 public PlayersViewController(PlayerService playerService, DivisionRepository divisionRepository) {
   this.playerService = playerService;
   this.divisionRepository = divisionRepository;
 }


    @GetMapping("/players")
    public String playersList(@AuthenticationPrincipal UserPrincipal principal,
                              HttpServletRequest request,
                              Model model) {
        if (principal == null) {
            return "redirect:/admin/view/auth/login";
        }
        model.addAttribute("baseUrl", MediaUrlUtil.baseUrl(request));
        model.addAttribute("activeMenu", "players");
        model.addAttribute("pageTitle", "Players");
        model.addAttribute("user", principal.getUser());
        return "admin/players/list";
    }


    @GetMapping("/players/new")
    public String newPlayer(@AuthenticationPrincipal UserPrincipal principal,
                            HttpServletRequest request,
                            Model model) {
        if (principal == null) {
            return "redirect:/admin/view/auth/login";
        }
        model.addAttribute("baseUrl", MediaUrlUtil.baseUrl(request));
        model.addAttribute("activeMenu", "players");
        model.addAttribute("pageTitle", "Add Player");
        model.addAttribute("user", principal.getUser());

        // Load divisions for the dropdown
        model.addAttribute("divisions", divisionRepository.findAll());

        // Create Player + attach empty User to bind form fields like user.nom, user.email, etc.
        Player p = new Player();
        p.setUser(new User());
        model.addAttribute("player", p);

        return "admin/players/form";
    }

 @GetMapping("/players/{id}/edit")
 public String editPlayer(@PathVariable Long id,
                          @AuthenticationPrincipal UserPrincipal principal,
                          HttpServletRequest request,
                          Model model) {
   if (principal == null) return "redirect:/admin/view/auth/login";
   model.addAttribute("baseUrl", MediaUrlUtil.baseUrl(request));
   model.addAttribute("activeMenu", "players");
   model.addAttribute("pageTitle", "Edit Player");
   model.addAttribute("user", principal.getUser());
   model.addAttribute("divisions", divisionRepository.findAll());
   model.addAttribute("player", playerService.getPlayerById(id));
   return "admin/players/form";
 }

 @GetMapping("/players/stats")
    public String stats(@AuthenticationPrincipal UserPrincipal principal,
                        HttpServletRequest request,
                        Model model) {
        if (principal == null) {
            return "redirect:/admin/view/auth/login";
        }
        model.addAttribute("baseUrl", MediaUrlUtil.baseUrl(request));
        model.addAttribute("activeMenu", "players" );
        model.addAttribute("pageTitle", "Player Statistics");
        model.addAttribute("user", principal.getUser());
        return "admin/players/stats";
    }
}





