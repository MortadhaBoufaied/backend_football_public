package com.footballacademy.services.division;

import com.footballacademy.model.Division;
import com.footballacademy.model.Player;
import com.footballacademy.repository.DivisionRepository;
import com.footballacademy.repository.PlayerRepository;
import com.footballacademy.services.academy.AcademyInfoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
@Transactional
public class DivisionService {

    private final DivisionRepository divisionRepository;
    private final PlayerRepository playerRepository;
    private final AcademyInfoService academyInfoService;

    public DivisionService(DivisionRepository divisionRepository,
                           PlayerRepository playerRepository,
                           AcademyInfoService academyInfoService) {
        this.divisionRepository = divisionRepository;
        this.playerRepository = playerRepository;
        this.academyInfoService = academyInfoService;
    }

    public List<Division> getAllDivisions() {
        List<Division> divisions = divisionRepository.findAll();
        return divisions != null ? divisions : Collections.emptyList();
    }

    public Division getDivisionById(Long id) {
        return divisionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Division not found with id: " + id));
    }

    public Division createDivision(Division division) {
        validateDivisionData(division);
        return divisionRepository.save(division);
    }

    public Division updateDivision(Long id, Division divisionDetails) {
        Division division = getDivisionById(id);
        division.setNom(divisionDetails.getNom());
        division.setCategorie(divisionDetails.getCategorie());
        return divisionRepository.save(division);
    }

    /**
     * NEW BEHAVIOR (your requirement):
     * - DO NOT delete the division row from divisions table.
     * - Remove divisionId from AcademyInfo.divisionsList (academy_info_divisions).
     * - Set division_id = NULL for all players currently in that division.
     */
    public void deleteDivision(Long id) {
        // Ensure division exists (so we return 404-like error if it doesn't)
        getDivisionById(id);

        // 1) Remove from academy divisions list
        // This uses your existing AcademyInfoService.removeDivision(Long). [1](https://fr-prod.asyncgw.teams.microsoft.com/v1/objects/0-frca-d14-ef394560a56060087b37c78cbb3eeaf0/views/original/allcodes.txt)
        academyInfoService.removeDivision(id);

        // 2) Unassign players from this division
        // Your existing pattern already uses findByDivisionId and p.setDivision(null). [1](https://fr-prod.asyncgw.teams.microsoft.com/v1/objects/0-frca-d14-ef394560a56060087b37c78cbb3eeaf0/views/original/allcodes.txt)
        List<Player> players = playerRepository.findByDivisionId(id);
        if (players != null && !players.isEmpty()) {
            for (Player p : players) {
                p.setDivision(null); // sets division_id = NULL
            }
            playerRepository.saveAll(players);
        }

        // 3) IMPORTANT: no divisionRepository.delete(...) here
    }

    public void addPlayer(Long divisionId, Long playerId) {
        Division division = getDivisionById(divisionId);
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new RuntimeException("Player not found with id: " + playerId));

        division.addPlayer(player);
        divisionRepository.save(division);
    }

    public void removePlayer(Long divisionId, Long playerId) {
        Division division = getDivisionById(divisionId);
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new RuntimeException("Player not found with id: " + playerId));

        if (!division.getPlayers().contains(player)) {
            throw new RuntimeException("Player is not in this division");
        }

        division.removePlayer(player);
        divisionRepository.save(division);
    }

    public List<Player> getDivisionPlayers(Long divisionId) {
        Division division = getDivisionById(divisionId);
        return division.getPlayers() != null ? division.getPlayers() : Collections.emptyList();
    }

    public List<Division> getDivisionsByCategory(String category) {
        List<Division> divisions = divisionRepository.findByCategorie(category);
        return divisions != null ? divisions : Collections.emptyList();
    }

    private void validateDivisionData(Division division) {
        if (division.getNom() == null || division.getNom().trim().isEmpty()) {
            throw new RuntimeException("Division name is required");
        }
        if (division.getCategorie() == null || division.getCategorie().trim().isEmpty()) {
            throw new RuntimeException("Division category is required");
        }
    }
}






