package com.footballacademy.repository;

import com.footballacademy.model.Trainer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrainerRepository extends JpaRepository<Trainer, Long> {

    List<Trainer> findBySpeciality(String speciality);

    @Query("select t from Trainer t join fetch t.user")
    List<Trainer> findAllWithUser();

    @Query("select t from Trainer t join fetch t.user where lower(t.speciality) = lower(:speciality)")
    List<Trainer> findBySpecialityWithUser(@Param("speciality") String speciality);

    @Query("select t from Trainer t join fetch t.user where t.division.id = :divisionId")
    List<Trainer> findByDivisionIdWithUser(@Param("divisionId") Long divisionId);
}

