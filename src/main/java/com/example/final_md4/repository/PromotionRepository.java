package com.example.final_md4.repository;

import com.example.final_md4.model.Promotion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Promotion Repository
 * Data access layer for Promotion entity
 */
@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Long> {

    /**
     * Search promotions by multiple criteria
     * All parameters are optional
     */
    @Query(value = "SELECT p FROM Promotion p WHERE " +
            "(:discount IS NULL OR p.discount = :discount) AND " +
            "(:startDate IS NULL OR p.startDate = :startDate) AND " +
            "(:endDate IS NULL OR p.endDate = :endDate)",
            countQuery = "SELECT COUNT(p) FROM Promotion p WHERE " + // Thêm countQuery
                    "(:discount IS NULL OR p.discount = :discount) AND " +
                    "(:startDate IS NULL OR p.startDate = :startDate) AND " +
                    "(:endDate IS NULL OR p.endDate = :endDate)")
    Page<Promotion> searchPromotions( // Trả về Page<Promotion>
                                      @Param("discount") BigDecimal discount,
                                      @Param("startDate") LocalDate startDate,
                                      @Param("endDate") LocalDate endDate,
                                      Pageable pageable // Thêm Pageable
    );

    /**
     * Find active promotions (current date between start and end date)
     */
    @Query("SELECT p FROM Promotion p WHERE :currentDate BETWEEN p.startDate AND p.endDate")
    Page<Promotion> findActivePromotions(@Param("currentDate") LocalDate currentDate, Pageable pageable);

    /**
     * Find upcoming promotions (start date after current date)
     */
    @Query("SELECT p FROM Promotion p WHERE p.startDate > :currentDate ORDER BY p.startDate ASC")
    Page<Promotion> findUpcomingPromotions(@Param("currentDate") LocalDate currentDate, Pageable pageable);

    /**
     * Find expired promotions (end date before current date)
     */
    @Query("SELECT p FROM Promotion p WHERE p.endDate < :currentDate ORDER BY p.endDate DESC")
    Page<Promotion> findExpiredPromotions(@Param("currentDate") LocalDate currentDate, Pageable pageable);

    /**
     * Count active promotions
     */
    @Query("SELECT COUNT(p) FROM Promotion p WHERE :currentDate BETWEEN p.startDate AND p.endDate")
    long countActivePromotions(@Param("currentDate") LocalDate currentDate);

    /**
     * Find all promotions ordered by start date descending
     */
    Page<Promotion> findAllByOrderByStartDateDesc(Pageable pageable);
}
