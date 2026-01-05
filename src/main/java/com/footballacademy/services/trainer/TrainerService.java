package com.footballacademy.services.trainer;

import com.footballacademy.DTO.TrainerCombinedDTO;
import com.footballacademy.model.Activity;
import com.footballacademy.model.Player;
import com.footballacademy.model.Trainer;
import com.footballacademy.model.User;
import com.footballacademy.model.Division;
import com.footballacademy.repository.ActivityRepository;
import com.footballacademy.repository.PlayerRepository;
import com.footballacademy.repository.TrainerRepository;
import com.footballacademy.repository.DivisionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Service
@Transactional
public class TrainerService {

    private final TrainerRepository trainerRepository;
    private final DivisionRepository divisionRepository;
    private final PlayerRepository playerRepository;
    private final ActivityRepository activityRepository;

    public TrainerService(TrainerRepository trainerRepository,
                          PlayerRepository playerRepository,
                          ActivityRepository activityRepository,
                          DivisionRepository divisionRepository) {
        this.trainerRepository = trainerRepository;
        this.playerRepository = playerRepository;
        this.activityRepository = activityRepository;
        this.divisionRepository = divisionRepository;
    }

    private TrainerCombinedDTO toDto(Trainer t) {
        User u = t.getUser();
        Long userId = (u != null ? u.getId() : t.getId());
        Long divisionId = (t.getDivision() != null ? t.getDivision().getId() : null);

        return new TrainerCombinedDTO(
                t.getId(),
                userId,
                (u != null ? u.getNom() : null),
                (u != null ? u.getEmail() : null),
                (u != null ? u.getTel() : null),
                t.getSpeciality(),
                t.getExperience(),
                t.getLicense(),
                t.getNotes(),
                divisionId
        );
    }

    @Transactional(readOnly = true)
    public List<TrainerCombinedDTO> getAllTrainersCombined() {
        List<Trainer> trainers = trainerRepository.findAllWithUser();
        if (trainers == null || trainers.isEmpty()) return Collections.emptyList();
        return trainers.stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public TrainerCombinedDTO getTrainerCombinedById(Long id) {
        return toDto(getTrainerById(id));
    }

    @Transactional(readOnly = true)
    public List<TrainerCombinedDTO> getTrainersBySpeciality(String speciality) {
        if (speciality == null || speciality.isBlank()) return getAllTrainersCombined();
        List<Trainer> trainers = trainerRepository.findBySpecialityWithUser(speciality);
        if (trainers == null || trainers.isEmpty()) return Collections.emptyList();
        return trainers.stream().map(this::toDto).toList();
    }

    public Trainer getTrainerById(Long id) {
        return trainerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Trainer not found with id: " + id));
    }

    public Trainer assignDivision(Long trainerId, Long divisionId) {
        Trainer trainer = getTrainerById(trainerId);
        if (divisionId != null) {
            Division division = divisionRepository.findById(divisionId)
                    .orElseThrow(() -> new RuntimeException("Division not found with id: " + divisionId));
            trainer.setDivision(division);
        } else {
            trainer.setDivision(null);
        }
        return trainerRepository.save(trainer);
    }

    @Transactional(readOnly = true)
    public List<Player> getTrainerPlayers(Long trainerId) {
        List<Player> players = playerRepository.findByTrainerId(trainerId);
        return players != null ? players : Collections.emptyList();
    }

    @Transactional(readOnly = true)
    public List<Activity> getTrainerActivities(Long trainerId) {
        List<Activity> activities = activityRepository.findByTrainerId(trainerId);
        return activities != null ? activities : Collections.emptyList();
    }

    public Activity planActivity(Long trainerId, Activity activityDetails) {
        activityDetails.setTrainerId(trainerId);
        if (activityDetails.getDate() == null) activityDetails.setDate(LocalDate.now());
        return activityRepository.save(activityDetails);
    }
}

