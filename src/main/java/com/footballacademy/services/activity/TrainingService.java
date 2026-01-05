package com.footballacademy.services.activity;

import com.footballacademy.model.Training;
import com.footballacademy.repository.TrainingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Service
@Transactional
public class TrainingService {

    private final TrainingRepository trainingRepository;

    public TrainingService(TrainingRepository trainingRepository) {
        this.trainingRepository = trainingRepository;
    }

    public Training recordAttendance(Long trainingId, List<Long> playerIds) {
        Training training = trainingRepository.findById(trainingId)
                .orElseThrow(() -> new RuntimeException("Training not found with id: " + trainingId));

        // In a real app, attendance would be stored in a join table
        // training.setAttendeeIds(playerIds);

        return trainingRepository.save(training);
    }

    public Training createTraining(Training training) {
        return trainingRepository.save(training);
    }

    public Training getTrainingById(Long id) {
        return trainingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Training not found with id: " + id));
    }

    public List<Training> getAllTrainings() {
        List<Training> trainings = trainingRepository.findAll();
        return trainings != null ? trainings : Collections.emptyList();
    }

    public List<Training> getTrainingsBySessionType(String sessionType) {
        List<Training> trainings = trainingRepository.findBySessionType(sessionType);
        return trainings != null ? trainings : Collections.emptyList();
    }

    public void deleteTraining(Long id) {
        Training training = getTrainingById(id);
        trainingRepository.delete(training);
    }

    public List<Training> getTrainingsByTrainer(Long trainerId) {
        List<Training> trainings = trainingRepository.findByTrainerId(trainerId);
        return trainings != null ? trainings : Collections.emptyList();
    }

    public List<Training> getTrainingsInDateRange(LocalDate start, LocalDate end) {
        List<Training> trainings = trainingRepository.findByDateBetween(start, end);
        return trainings != null ? trainings : Collections.emptyList();
    }
}






