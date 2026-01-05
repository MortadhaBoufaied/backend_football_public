package com.footballacademy.repository;

import com.footballacademy.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByPlayerId(Long playerId);
    List<Payment> findByParentId(Long parentId);

    // find payments of a parent that are not paid
    List<Payment> findByIsPaidFalseAndParentId(Long parentId);

    // all payments not paid
    List<Payment> findByIsPaidFalse();

    // payments by year and month (uses JPQL)
    @Query("SELECT p FROM Payment p WHERE YEAR(p.mois) = :year AND MONTH(p.mois) = :month")
    List<Payment> findByMonth(@Param("year") int year, @Param("month") int month);
}






