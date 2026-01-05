package com.footballacademy.repository;

import com.footballacademy.model.Training;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TrainingRepository extends JpaRepository<Training, Long> {

    // ✅ Get trainings for a specific trainer
    List<Training> findByTrainerId(Long trainerId);

    // ✅ Get trainings within a date range
    List<Training> findByDateBetween(LocalDate start, LocalDate end);

    // ✅ Optional: search by session type
    List<Training> findBySessionType(String sessionType);
}






