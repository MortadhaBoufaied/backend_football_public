package com.footballacademy.repository;

import com.footballacademy.model.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlayerRepository extends JpaRepository<Player, Long> {

    List<Player> findByParentId(Long parentId);
    List<Player> findByTrainerId(Long trainerId);
    List<Player> findByDivisionId(Long divisionId);

    List<Player> findByDivisionIsNull();

    @Query("SELECT p FROM Player p WHERE p.user.nom LIKE %:nom%")
    List<Player> findByUserNomContaining(@Param("nom") String nom);

    @Query("SELECT p FROM Player p WHERE LOWER(p.user.nom) LIKE LOWER(CONCAT('%', :nom, '%'))")
    List<Player> findByUserNomContainingIgnoreCase(@Param("nom") String nom);

    @Query("""
            select distinct p from Player p
            join fetch p.user
            left join fetch p.division
            left join fetch p.parent
            left join fetch p.trainer
           """)
    List<Player> findAllWithUserAndRefs();

    @Query("""
            select distinct p from Player p
            join fetch p.user
            left join fetch p.division
            left join fetch p.parent
            left join fetch p.trainer
            where p.division.id = :divisionId
           """)
    List<Player> findByDivisionIdWithUserAndRefs(@Param("divisionId") Long divisionId);

    @Query("""
            select distinct p from Player p
            join fetch p.user
            left join fetch p.parent
            left join fetch p.trainer
            where p.division is null
           """)
    List<Player> findByDivisionIsNullWithUserAndRefs();
}

