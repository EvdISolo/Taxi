package com.example.OnlineMirniy.controller;

import com.example.OnlineMirniy.entity.Business;
import com.example.OnlineMirniy.entity.Category;
import com.example.OnlineMirniy.entity.Schedule;
import com.example.OnlineMirniy.repository.BusinessRepository;
import com.example.OnlineMirniy.repository.CategoryRepository;
import com.example.OnlineMirniy.repository.ScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;


import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CatalogController {

    private final CategoryRepository categoryRepository;
    private final BusinessRepository businessRepository;
    private final ScheduleRepository scheduleRepository;
    @GetMapping("/categories")
    public List<Category> getCategories() {
        return categoryRepository.findAllByOrderBySortOrderAsc();
    }

    @GetMapping("/categories/{id}/businesses")
    public List<Business> getBusinessesByCategory(@PathVariable Long id) {
        return businessRepository.findByCategoryIdAndIsActiveTrueOrderByIsVipDescNameAsc(id);
    }

    @GetMapping("/businesses/free-slots")
    public List<Business> getFreeSlotsToday() {
        return businessRepository.findByIsActiveTrueAndFreeSlotUntilAfterOrderByIsVipDesc(LocalDateTime.now());
    }

    @GetMapping("/businesses/search")
    public List<Business> search(@RequestParam String q) {
        return businessRepository.search(q);
    }

    @GetMapping("/schedules")
    public List<Schedule> getSchedules() {
        return scheduleRepository.findAllByOrderBySortOrderAsc();
    }
}
