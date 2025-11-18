package com.example.final_md4.service;

import com.example.final_md4.model.Promotion;
import com.example.final_md4.repository.PromotionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

/**
 * Promotion Service Implementation
 * Implements business logic for Promotion management
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PromotionServiceImpl implements PromotionService {
    private final PromotionRepository promotionRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<Promotion> getAllPromotions(Pageable pageable) {
        log.info("Fetching all promotions");
        return promotionRepository.findAllByOrderByStartDateDesc(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Promotion> getPromotionById(Long id) {
        log.info("Fetching promotion with id: {}", id);
        return promotionRepository.findById(id);
    }

    @Override
    public Promotion savePromotion(Promotion promotion) {
        validatePromotion(promotion);
        log.info("Saving promotion: {}", promotion.getTitle());
        return promotionRepository.save(promotion);
    }

    @Override
    public void deletePromotion(Long id) {
        log.info("Deleting promotion with id: {}", id);
        if (!promotionRepository.existsById(id)) {
            throw new IllegalArgumentException("Promotion not found with id: " + id);
        }
        promotionRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Promotion> searchPromotions(BigDecimal discount, LocalDate startDate, LocalDate endDate, Pageable pageable) { // Sửa ở đây
        log.info("Searching promotions (paginated)");
        return promotionRepository.searchPromotions(discount, startDate, endDate, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Promotion> getActivePromotions(Pageable pageable) {
        log.info("Fetching active promotions");
        return promotionRepository.findActivePromotions(LocalDate.now(), pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Promotion> getUpcomingPromotions(Pageable pageable) {
        log.info("Fetching upcoming promotions");
        return promotionRepository.findUpcomingPromotions(LocalDate.now(),pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Promotion> getExpiredPromotions(Pageable pageable) {
        log.info("Fetching expired promotions");
        return promotionRepository.findExpiredPromotions(LocalDate.now(),pageable);
    }


    @Override
    @Transactional(readOnly = true)
    public long countActivePromotions() {
        return promotionRepository.countActivePromotions(LocalDate.now());
    }


    @Override
    public boolean isValidDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            return false;
        }

        long daysBetween = ChronoUnit.DAYS.between(startDate, endDate);
        return daysBetween >= 1;
    }

    /**
     * Validate promotion data
     */
    private void validatePromotion(Promotion promotion) {
        // Validate discount amount
        if (promotion.getDiscount().compareTo(new BigDecimal("10000")) < 0) {
            throw new IllegalArgumentException("Mức giảm giá phải lớn hơn 10.000 VNĐ");
        }

        // Validate date range
        if (!isValidDateRange(promotion.getStartDate(), promotion.getEndDate())) {
            throw new IllegalArgumentException(
                    "Thời gian kết thúc phải lớn hơn thời gian bắt đầu ít nhất 1 ngày"
            );
        }

        // Validate start date (only for new promotions)
        if (promotion.getId() == null && promotion.getStartDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Thời gian bắt đầu phải lớn hơn thời gian hiện tại"
            );
        }

        log.info("Promotion validation passed for: {}", promotion.getTitle());
    }
}
