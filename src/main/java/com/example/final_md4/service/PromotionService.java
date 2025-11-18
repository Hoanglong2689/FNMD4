package com.example.final_md4.service;

import com.example.final_md4.model.Promotion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PromotionService {
    /**
     * Get all promotions
     */
    Page<Promotion> getAllPromotions(Pageable pageable);

    /**
     * Get promotion by ID
     */
    Optional<Promotion> getPromotionById(Long id);

    /**
     * Save or update promotion
     */
    Promotion savePromotion(Promotion promotion);

    /**
     * Delete promotion by ID
     */
    void deletePromotion(Long id);

    /**
     * Search promotions by criteria
     */
    Page<Promotion> searchPromotions(BigDecimal discount, LocalDate startDate, LocalDate endDate, Pageable pageable);

    /**
     * Get active promotions
     */
    Page<Promotion> getActivePromotions(Pageable pageable);

    /**
     * Get upcoming promotions
     */
    Page<Promotion> getUpcomingPromotions(Pageable pageable);

    /**
     * Get expired promotions
     */
    Page<Promotion> getExpiredPromotions(Pageable pageable);

    /**
     * Count active promotions
     */
    long countActivePromotions();

    /**
     * Validate promotion dates
     */
    boolean isValidDateRange(LocalDate startDate, LocalDate endDate);
}
