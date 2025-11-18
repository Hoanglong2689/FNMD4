package com.example.final_md4.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Promotion Entity
 * Represents a cinema promotion program
 */
@Entity
@Table(name = "promotions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Promotion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tiêu đề là bắt buộc")
    @Size(min = 3, max = 255, message = "Tiêu đề phải từ 3 đến 255 ký tự")
    @Column(nullable = false)
    private String title;

    @NotNull(message = "Thời gian bắt đầu là bắt buộc")
    @Future(message = "Thời gian bắt đầu phải lớn hơn thời gian hiện tại")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @NotNull(message = "Thời gian kết thúc là bắt buộc")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @NotNull(message = "Mức giảm giá là bắt buộc")
    @DecimalMin(value = "10000.00", message = "Mức giảm giá phải lớn hơn 10.000 VNĐ")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal discount;

    @NotBlank(message = "Chi tiết là bắt buộc")
    @Size(min = 10, max = 1000, message = "Chi tiết phải từ 10 đến 1000 ký tự")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String details;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Pre-persist callback
     * Sets creation timestamp
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    /**
     * Pre-update callback
     * Updates modification timestamp
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Custom validation for date range
     * End date must be at least 1 day after start date
     */
    @AssertTrue(message = "Thời gian kết thúc phải lớn hơn thời gian bắt đầu ít nhất 1 ngày")
    public boolean isValidDateRange() {
        if (startDate == null || endDate == null) {
            return true; // Let @NotNull handle null values
        }
        return endDate.isAfter(startDate);
    }
}
