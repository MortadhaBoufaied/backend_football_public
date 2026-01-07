package com.footballacademy.repository;

import com.footballacademy.model.Parent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ParentRepository extends JpaRepository<Parent, Long> {

    @Query("select p from Parent p join fetch p.user")
    List<Parent> findAllWithUser();
}






