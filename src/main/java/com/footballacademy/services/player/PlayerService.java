package com.footballacademy.services.player;

import com.footballacademy.DTO.PlayerCombinedDTO;
import com.footballacademy.model.*;
import com.footballacademy.repository.DivisionRepository;
import com.footballacademy.repository.ParentRepository;
import com.footballacademy.repository.PlayerRepository;
import com.footballacademy.repository.TrainerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
@Transactional
public class PlayerService {

    private final PlayerRepository playerRepository;
    private final DivisionRepository divisionRepository;
    private final ParentRepository parentRepository;
    private final TrainerRepository trainerRepository;

    public PlayerService(PlayerRepository playerRepository,
                         DivisionRepository divisionRepository,
                         ParentRepository parentRepository,
                         TrainerRepository trainerRepository) {
        this.playerRepository = playerRepository;
        this.divisionRepository = divisionRepository;
        this.parentRepository = parentRepository;
        this.trainerRepository = trainerRepository;
    }

    private PlayerCombinedDTO toDto(Player p) {
        User u = p.getUser();
        Long userId = (u != null ? u.getId() : p.getId());
        return new PlayerCombinedDTO(
                p.getId(),
                userId,
                (u != null ? u.getNom() : null),
                (u != null ? u.getEmail() : null),
                (u != null ? u.getTel() : null),
                (u != null ? u.getDateNaiss() : null),
                p.getPosition(),
                p.getAge(),
                p.getNationality(),
                ((p.getImageUrl() != null && !p.getImageUrl().isBlank()) ? p.getImageUrl() : ""),
                p.isPaid(),
                p.getHeight(),
                p.getWeight(),
                p.getGoals(),
                p.getAssists(),
                p.getMatches(),
                p.getAverageRating(),
                (p.getDivision() != null ? p.getDivision().getId() : null),
                (p.getParent() != null ? p.getParent().getId() : null),
                (p.getTrainer() != null ? p.getTrainer().getId() : null)
        );
    }

    public List<Player> getAllPlayers() {
        List<Player> players = playerRepository.findAll();
        return players != null ? players : Collections.emptyList();
    }

    @Transactional(readOnly = true)
    public List<PlayerCombinedDTO> getAllPlayersCombined() {
        List<Player> players = playerRepository.findAllWithUserAndRefs();
        if (players == null || players.isEmpty()) return Collections.emptyList();
        return players.stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<PlayerCombinedDTO> getPlayersCombinedByDivision(Long divisionId) {
        List<Player> players = playerRepository.findByDivisionIdWithUserAndRefs(divisionId);
        if (players == null || players.isEmpty()) return Collections.emptyList();
        return players.stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<PlayerCombinedDTO> getPlayersWithoutDivisionCombined() {
        List<Player> players = playerRepository.findByDivisionIsNullWithUserAndRefs();
        if (players == null || players.isEmpty()) return Collections.emptyList();
        return players.stream().map(this::toDto).toList();
    }

    public Player getPlayerById(Long id) {
        return playerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Player not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public PlayerCombinedDTO getPlayerCombinedById(Long id) {
        return toDto(getPlayerById(id));
    }

    public Player createPlayer(Player player) {
        return playerRepository.save(player);
    }

    public Player updatePlayer(Long id, Player playerDetails) {
        Player existing = getPlayerById(id);
        existing.setPosition(playerDetails.getPosition());
        existing.setAge(playerDetails.getAge());
        existing.setNationality(playerDetails.getNationality());
        existing.setPhone(playerDetails.getPhone());
        existing.setImageUrl(playerDetails.getImageUrl());
        existing.setPaid(playerDetails.isPaid());
        existing.setHeight(playerDetails.getHeight());
        existing.setWeight(playerDetails.getWeight());
        return playerRepository.save(existing);
    }

    public void deletePlayer(Long id) {
        playerRepository.delete(getPlayerById(id));
    }

    public Player assignRelations(Long playerId, Long divisionId, Long trainerId, Long parentId) {
        Player player = getPlayerById(playerId);

        if (divisionId != null) {
            var division = divisionRepository.findById(divisionId)
                    .orElseThrow(() -> new RuntimeException("Division not found"));
            player.setDivision(division);
        } else {
            player.setDivision(null);
        }

        if (trainerId != null) {
            var trainer = trainerRepository.findById(trainerId)
                    .orElseThrow(() -> new RuntimeException("Trainer not found"));
            player.setTrainer(trainer);
        } else {
            player.setTrainer(null);
        }

        if (parentId != null) {
            var parent = parentRepository.findById(parentId)
                    .orElseThrow(() -> new RuntimeException("Parent not found"));
            player.setParent(parent);
        } else {
            player.setParent(null);
        }

        return playerRepository.save(player);
    }
}

