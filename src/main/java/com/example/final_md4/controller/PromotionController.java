package com.example.final_md4.controller;

import com.example.final_md4.model.Promotion;
import com.example.final_md4.service.PromotionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;


@Controller
@RequestMapping("/promotions")
@RequiredArgsConstructor
@Slf4j
public class PromotionController {
    private final PromotionService promotionService;


    @GetMapping({"", "/"})
    public String listPromotions(Model model,
                                 @PageableDefault(size = 5, sort = "startDate", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Accessing promotion list");
        Page<Promotion> promotionPage = promotionService.getAllPromotions(pageable);
        model.addAttribute("promotionPage", promotionPage);
        model.addAttribute("totalCount", promotionPage.getTotalElements());
        model.addAttribute("activeCount", promotionService.countActivePromotions());
        return "promotion-list";
    }

    @GetMapping("/new")
    public String showAddForm(Model model) {
        log.info("Accessing new promotion form");
        model.addAttribute("promotion", new Promotion());
        model.addAttribute("isEdit", false);
        return "promotion-form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model,
                               RedirectAttributes redirectAttributes) {
        log.info("Accessing edit form for promotion id: {}", id);

        return promotionService.getPromotionById(id)
                .map(promotion -> {
                    model.addAttribute("promotion", promotion);
                    model.addAttribute("isEdit", true);
                    return "promotion-form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage",
                            "Không tìm thấy khuyến mãi với ID: " + id);
                    return "redirect:/promotions";
                });
    }


    @PostMapping("/save")
    public String savePromotion(@Valid @ModelAttribute("promotion") Promotion promotion,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        log.info("Saving promotion: {}", promotion.getTitle());

        // Check for validation errors
        if (bindingResult.hasErrors()) {
            log.warn("Validation errors found: {}", bindingResult.getAllErrors());
            model.addAttribute("isEdit", promotion.getId() != null);
            return "promotion-form";
        }

        try {
            // Additional custom validation
            if (!promotionService.isValidDateRange(promotion.getStartDate(), promotion.getEndDate())) {
                bindingResult.rejectValue("endDate", "error.promotion",
                        "Thời gian kết thúc phải lớn hơn thời gian bắt đầu ít nhất 1 ngày");
                model.addAttribute("isEdit", promotion.getId() != null);
                return "promotion-form";
            }

            // Save promotion
            Promotion savedPromotion = promotionService.savePromotion(promotion);

            String successMessage = (promotion.getId() == null)
                    ? "Thêm khuyến mãi thành công!"
                    : "Cập nhật khuyến mãi thành công!";

            redirectAttributes.addFlashAttribute("successMessage", successMessage);
            redirectAttributes.addFlashAttribute("savedPromotion", savedPromotion);

            return "redirect:/promotions";

        } catch (IllegalArgumentException e) {
            log.error("Error saving promotion: {}", e.getMessage());
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("isEdit", promotion.getId() != null);
            return "promotion-form";
        }
    }

    /**
     * Delete promotion
     */
    @GetMapping("/delete/{id}")
    public String deletePromotion(@PathVariable("id") Long id,
                                  RedirectAttributes redirectAttributes) {
        log.info("Deleting promotion with id: {}", id);

        try {
            // Get promotion title before deletion for confirmation message
            String promotionTitle = promotionService.getPromotionById(id)
                    .map(Promotion::getTitle)
                    .orElse("Unknown");

            promotionService.deletePromotion(id);

            redirectAttributes.addFlashAttribute("successMessage",
                    "Đã xóa khuyến mãi \"" + promotionTitle + "\" thành công!");

        } catch (IllegalArgumentException e) {
            log.error("Error deleting promotion: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/promotions";
    }

    /**
     * Search promotions by multiple criteria
     */
    @GetMapping("/search")
    public String searchPromotions(
            @RequestParam(value = "discount", required = false) BigDecimal discount,
            @RequestParam(value = "startDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(value = "endDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Model model,
            @PageableDefault(size = 5, sort = "startDate", direction = Sort.Direction.DESC) Pageable pageable) {

        log.info("Searching promotions - discount: {}, startDate: {}, endDate: {}",
                discount, startDate, endDate);

        Page<Promotion> promotionPage;

        // If all search params are null, return all promotions
        if (discount == null && startDate == null && endDate == null) {
            promotionPage = promotionService.getAllPromotions(pageable);
        } else {
            promotionPage = promotionService.searchPromotions(discount, startDate, endDate, pageable);
        }

        model.addAttribute("promotionPage", promotionPage); // Gửi Page

        model.addAttribute("totalCount", promotionPage.getTotalElements());
        model.addAttribute("activeCount", promotionService.countActivePromotions());
        model.addAttribute("searchDiscount", discount);
        model.addAttribute("searchStartDate", startDate);
        model.addAttribute("searchEndDate", endDate);

        return "promotion-list";
    }

    /**
     * Get active promotions
     */
    @GetMapping("/active")
    public String getActivePromotions(Model model,
                                      @PageableDefault(size = 5, sort = "startDate", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Fetching active promotions");
        Page<Promotion> promotionPage = promotionService.getActivePromotions(pageable);
        model.addAttribute("promotionPage", promotionPage);
        model.addAttribute("totalCount", promotionPage.getTotalElements());
        model.addAttribute("filterType", "active");
        return "promotion-list";
    }

    /**
     * Get upcoming promotions
     */
    @GetMapping("/upcoming")
    public String getUpcomingPromotions(Model model,
                                        @PageableDefault(size = 5, sort = "startDate", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Fetching upcoming promotions");
        Page<Promotion> promotionPage = promotionService.getActivePromotions(pageable);
        model.addAttribute("promotionPage", promotionPage);
        model.addAttribute("totalCount", promotionPage.getTotalElements());
        model.addAttribute("filterType", "upcoming");
        return "promotion-list";
    }

    /**
     * Get expired promotions
     */
    @GetMapping("/expired")
    public String getExpiredPromotions(Model model,
                                       @PageableDefault(size = 5, sort = "startDate", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("Fetching expired promotions");
        Page<Promotion> promotionPage = promotionService.getActivePromotions(pageable);
        model.addAttribute("promotionPage", promotionPage);
        model.addAttribute("totalCount", promotionPage.getTotalElements());
        model.addAttribute("filterType", "expired");
        return "promotion-list";
    }

    /**
     * Home page redirect
     */
    @GetMapping("/home")
    public String home() {
        return "redirect:/promotions";
    }
}
