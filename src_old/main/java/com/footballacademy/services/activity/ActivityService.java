package com.footballacademy.services.activity;

import com.footballacademy.model.Activity;
import com.footballacademy.model.Player;
import com.footballacademy.repository.ActivityRepository;
import com.footballacademy.repository.PlayerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Service
@Transactional
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final PlayerRepository playerRepository;

    public ActivityService(ActivityRepository activityRepository, PlayerRepository playerRepository) {
        this.activityRepository = activityRepository;
        this.playerRepository = playerRepository;
    }

    public List<Activity> getAllActivities() {
        List<Activity> activities = activityRepository.findAll();
        return activities != null ? activities : Collections.emptyList();
    }

    public Activity getActivityById(Long id) {
        return activityRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Activity not found with id: " + id));
    }

    public Activity createActivity(Activity activity) {
        validateActivityData(activity);
        return activityRepository.save(activity);
    }

    public Activity updateActivity(Long id, Activity activityDetails) {
        Activity activity = getActivityById(id);
        activity.setTitre(activityDetails.getTitre());
        activity.setDescription(activityDetails.getDescription());
        activity.setDate(activityDetails.getDate());
        activity.setLieu(activityDetails.getLieu());
        activity.setTrainerId(activityDetails.getTrainerId());
        return activityRepository.save(activity);
    }

    public void deleteActivity(Long id) {
        Activity activity = getActivityById(id);
        activityRepository.delete(activity);
    }

    public void addParticipant(Long activityId, Long playerId) {
        Activity activity = getActivityById(activityId);
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new RuntimeException("Player not found with id: " + playerId));

        // Simulate participant addition (real implementation would require a join table)
    }

    public void removeParticipant(Long activityId, Long playerId) {
        Activity activity = getActivityById(activityId);
        // Simulate participant removal (real implementation would require a join table)
    }

    public List<Activity> getActivitiesByDateRange(LocalDate startDate, LocalDate endDate) {
        List<Activity> activities = activityRepository.findByDateBetween(startDate, endDate);
        return activities != null ? activities : Collections.emptyList();
    }

    public List<Activity> getActivitiesByTrainer(Long trainerId) {
        List<Activity> activities = activityRepository.findByTrainerId(trainerId);
        return activities != null ? activities : Collections.emptyList();
    }

    public List<Activity> getUpcomingActivities() {
        List<Activity> activities = activityRepository.findUpcomingActivities(LocalDate.now());
        return activities != null ? activities : Collections.emptyList();
    }

    private void validateActivityData(Activity activity) {
        if (activity.getDate() == null) throw new RuntimeException("Activity date is required");
        if (activity.getDate().isBefore(LocalDate.now())) throw new RuntimeException("Activity date cannot be in the past");
        if (activity.getTitre() == null || activity.getTitre().trim().isEmpty())
            throw new RuntimeException("Activity title is required");
    }
}






