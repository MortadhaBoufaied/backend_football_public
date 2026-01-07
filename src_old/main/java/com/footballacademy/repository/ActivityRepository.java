package com.footballacademy.repository;

import com.footballacademy.model.Activity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {

    List<Activity> findByDateBetween(LocalDate start, LocalDate end);

    List<Activity> findByTrainerId(Long trainerId);

    // Optional: upcoming activities from today onward
    @Query("SELECT a FROM Activity a WHERE a.date >= :today ORDER BY a.date ASC")
    List<Activity> findUpcomingActivities(@Param("today") LocalDate today);

    @Query("SELECT a FROM Activity a WHERE YEAR(a.date) = :year AND MONTH(a.date) = :month")
    List<Activity> findByDateYearAndMonth(@Param("year") int year, @Param("month") int month);
}






