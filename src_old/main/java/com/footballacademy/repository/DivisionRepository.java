package com.footballacademy.repository;

import com.footballacademy.model.Division;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface DivisionRepository extends JpaRepository<Division, Long> {

    List<Division> findByCategorie(String categorie);

    Optional<Division> findByNomIgnoreCase(String nom);

    Optional<Division> findByNomIgnoreCaseAndCategorieIgnoreCase(String nom, String categorie);

    @EntityGraph(attributePaths = {"players"})
    List<Division> findAllBy();

    // ✅ FIX: move “WithPlayers” BEFORE “ById”
    @EntityGraph(attributePaths = {"players"})
    Optional<Division> findWithPlayersById(Long id);
}






