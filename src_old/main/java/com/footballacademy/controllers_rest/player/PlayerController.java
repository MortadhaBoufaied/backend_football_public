package com.footballacademy.controllers_rest.player;

import com.footballacademy.DTO.PlayerCombinedDTO;
import com.footballacademy.model.Player;
import com.footballacademy.services.player.PlayerService;
import com.footballacademy.util.MediaUrlUtil;
import com.footballacademy.util.PlayerImageDefaults;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/players")
@CrossOrigin(origins = "*")
public class PlayerController {

    private final PlayerService playerService;

    public PlayerController(PlayerService playerService,
                            com.footballacademy.repository.UserRepository userRepository,
                            com.footballacademy.repository.RoleRepository roleRepository,
                            com.footballacademy.repository.DivisionRepository divisionRepository,
                            com.footballacademy.repository.ParentRepository parentRepository,
                            com.footballacademy.repository.TrainerRepository trainerRepository,
                            org.springframework.security.crypto.password.PasswordEncoder passwordEncoder) {
        this.playerService = playerService;
    }

    @GetMapping
    public ResponseEntity<?> getAllPlayers(HttpServletRequest request) {
        try {
            List<PlayerCombinedDTO> players = playerService.getAllPlayersCombined();
            if (players == null || players.isEmpty()) return ResponseEntity.ok(Collections.emptyList());
            List<PlayerCombinedDTO> mapped = players.stream().map(dto -> toAbsolute(dto, request)).toList();
            return ResponseEntity.ok(mapped);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch players: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getPlayerById(@PathVariable Long id, HttpServletRequest request) {
        try {
            PlayerCombinedDTO dto = playerService.getPlayerCombinedById(id);
            return ResponseEntity.ok(toAbsolute(dto, request));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Player not found: " + e.getMessage()));
        }
    }

    @GetMapping("/division/{divisionId}")
    public ResponseEntity<?> getPlayersByDivision(@PathVariable("divisionId") Long divisionId, HttpServletRequest request) {
        try {
            List<PlayerCombinedDTO> players = playerService.getPlayersCombinedByDivision(divisionId);
            return ResponseEntity.ok(players.stream().map(dto -> toAbsolute(dto, request)).toList());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}/relations")
    public ResponseEntity<?> updateRelations(@PathVariable Long id, @RequestBody Map<String, Object> body, HttpServletRequest request) {
        try {
            Long divisionId = body.get("divisionId") == null ? null : Long.valueOf(body.get("divisionId").toString());
            Long trainerId = body.get("trainerId") == null ? null : Long.valueOf(body.get("trainerId").toString());
            Long parentId = body.get("parentId") == null ? null : Long.valueOf(body.get("parentId").toString());
            playerService.assignRelations(id, divisionId, trainerId, parentId);
            return ResponseEntity.ok(toAbsolute(playerService.getPlayerCombinedById(id), request));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/unassigned")
    public ResponseEntity<?> getUnassignedPlayers(HttpServletRequest request) {
        try {
            List<PlayerCombinedDTO> players = playerService.getPlayersWithoutDivisionCombined();
            return ResponseEntity.ok(players.stream().map(dto -> toAbsolute(dto, request)).toList());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    private PlayerCombinedDTO toAbsolute(PlayerCombinedDTO dto, HttpServletRequest request) {
        String rel = PlayerImageDefaults.resolveRelative(dto.imageUrl());
        String abs = MediaUrlUtil.toAbsolute(request, rel);
        return new PlayerCombinedDTO(
                dto.id(), dto.userId(), dto.nom(), dto.email(), dto.tel(), dto.dateNaissance(),
                dto.position(), dto.age(), dto.nationalite(), abs,
                dto.paid(), dto.height(), dto.weight(),
                dto.goals(), dto.assists(), dto.matches(), dto.rating(),
                dto.divisionId(), dto.parentId(), dto.trainerId()
        );
    }
}

