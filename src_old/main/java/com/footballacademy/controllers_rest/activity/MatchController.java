package com.footballacademy.controllers_rest.activity;

import com.footballacademy.model.Match;
import com.footballacademy.services.activity.MatchService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/matches")
@CrossOrigin(origins = "*")
public class MatchController {

    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @GetMapping
    public ResponseEntity<?> getAllMatches() {
        System.out.println("Getting all matches");
        try {
            List<Match> matches = matchService.getAllMatches();
            if (matches == null || matches.isEmpty()) {
                return ResponseEntity.ok(Collections.emptyList());
            }
            return ResponseEntity.ok(matches);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch matches: " + e.getMessage()));
        }
    }

    @PostMapping("/{id}/record-result")
    public ResponseEntity<?> recordResult(@PathVariable Long id, @RequestBody String result) {
        try {
            if (id == null || id <= 0) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Invalid match ID"));
            }
            if (result == null || result.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Result cannot be empty"));
            }
            Match updatedMatch = matchService.recordResult(id, result);
            return ResponseEntity.ok(updatedMatch);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Match not found: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to record result: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getMatchById(@PathVariable Long id) {
        try {
            if (id == null || id <= 0) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Invalid match ID"));
            }
            Match match = matchService.getMatchById(id);
            return ResponseEntity.ok(match);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Match not found: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch match: " + e.getMessage()));
        }
    }

    @GetMapping("/upcoming")
    public ResponseEntity<?> getUpcomingMatches() {
        try {
            List<Match> matches = matchService.getUpcomingMatches();
            if (matches == null || matches.isEmpty()) {
                return ResponseEntity.ok(Collections.emptyList());
            }
            return ResponseEntity.ok(matches);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Failed to fetch upcoming matches: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch upcoming matches: " + e.getMessage()));
        }
    }

    @GetMapping("/date-range")
    public ResponseEntity<?> getMatchesInDateRange(
            @RequestParam String start,
            @RequestParam String end) {
        try {
            LocalDate startDate = LocalDate.parse(start);
            LocalDate endDate = LocalDate.parse(end);
            List<Match> matches = matchService.getMatchesInDateRange(startDate, endDate);
            if (matches == null || matches.isEmpty()) {
                return ResponseEntity.ok(Collections.emptyList());
            }
            return ResponseEntity.ok(matches);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid date format or range: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch matches in date range: " + e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> createMatch(@RequestBody Match match) {
        try {
            if (match == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Match data cannot be null"));
            }
             // Trainer month restriction
      try {
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
          boolean isTrainer = auth.getAuthorities() != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_TRAINER") || a.getAuthority().equals("TRAINER"));
          if (isTrainer) {
            java.time.LocalDate d = java.time.LocalDate.parse(match.getDate().toString());
            java.time.LocalDate now = java.time.LocalDate.now();
            if (d.getYear() != now.getYear() || d.getMonthValue() != now.getMonthValue()) {
              throw new RuntimeException("Trainer can only add matches for the current month");
            }
          }
        }
      } catch (Exception ex) {
        throw ex instanceof RuntimeException ? (RuntimeException) ex : new RuntimeException(ex.getMessage());
      }
      Match createdMatch = matchService.createMatch(match);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdMatch);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Failed to create match: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to create match: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMatch(@PathVariable Long id) {
        try {
            if (id == null || id <= 0) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Invalid match ID"));
            }
            matchService.deleteMatch(id);
            return ResponseEntity.ok(Map.of("message", "Match deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Match not found for deletion: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to delete match: " + e.getMessage()));
        }
    }
}






