package com.example.OnlineMirniy.controller;

import com.example.OnlineMirniy.entity.Business;
import com.example.OnlineMirniy.entity.Category;
import com.example.OnlineMirniy.entity.Schedule;
import com.example.OnlineMirniy.repository.BusinessRepository;
import com.example.OnlineMirniy.repository.CategoryRepository;
import com.example.OnlineMirniy.repository.ScheduleRepository;
import com.example.OnlineMirniy.repository.ServiceRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final CategoryRepository categoryRepository;
    private final BusinessRepository businessRepository;
    private final ScheduleRepository scheduleRepository;
    private final ServiceRequestRepository requestRepository;

    @GetMapping
    public String adminPage(Model model) {
        model.addAttribute("categories", categoryRepository.findAllByOrderBySortOrderAsc());
        model.addAttribute("businesses", businessRepository.findAll());
        model.addAttribute("schedules", scheduleRepository.findAllByOrderBySortOrderAsc());
        model.addAttribute("newBusiness", new Business());
        return "admin";

    }


    // --- ЗАВЕДЕНИЯ И МАСТЕРА ---
    @PostMapping("/businesses/add")
    public String addBusiness(@ModelAttribute Business business) {
        business.setIsActive(true);
        if (business.getIsVip() == null) {
            business.setIsVip(false);
        }
        if (business.getFreeSlotText() != null && !business.getFreeSlotText().isBlank()) {
            business.setFreeSlotUntil(LocalDateTime.now().plusHours(4));
        } else {
            business.setFreeSlotText(null);
        }
        business.setCreatedAt(LocalDateTime.now());
        businessRepository.save(business);
        return "redirect:/admin";
    }

    @PostMapping("/businesses/{id}/toggle-slot")
    public String toggleFreeSlot(@PathVariable Long id,
                                 @RequestParam(defaultValue = "Есть свободное окно прямо сейчас!") String slotText) {
        businessRepository.findById(id).ifPresent(b -> {
            if (b.getFreeSlotUntil() != null && b.getFreeSlotUntil().isAfter(LocalDateTime.now())) {
                b.setFreeSlotText(null);
                b.setFreeSlotUntil(null);
            } else {
                b.setFreeSlotText(slotText);
                b.setFreeSlotUntil(LocalDateTime.now().plusHours(3));
            }
            businessRepository.save(b);
        });
        return "redirect:/admin";
    }

    @PostMapping("/businesses/{id}/delete")
    public String deleteBusiness(@PathVariable Long id) {
        businessRepository.deleteById(id);
        return "redirect:/admin";
    }

    // --- КАТЕГОРИИ ---
    @PostMapping("/categories/add")
    public String addCategory(@RequestParam String title,
                              @RequestParam(defaultValue = "ic_default") String iconName,
                              @RequestParam(defaultValue = "10") Integer sortOrder) {
        Category category = new Category();
        category.setTitle(title);
        category.setIconName(iconName);
        category.setSortOrder(sortOrder);
        categoryRepository.save(category);
        return "redirect:/admin";
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id) {
        categoryRepository.deleteById(id);
        return "redirect:/admin";
    }

    // --- РАСПИСАНИЯ И ПОЛЕЗНЫЕ ТЕЛЕФОНЫ ---
    @PostMapping("/schedules/add")
    public String addSchedule(@RequestParam String type,
                              @RequestParam String title,
                              @RequestParam String content,
                              @RequestParam(defaultValue = "1") Integer sortOrder) {
        Schedule schedule = new Schedule();
        schedule.setType(type);
        schedule.setTitle(title);
        schedule.setContent(content);
        schedule.setSortOrder(sortOrder);
        scheduleRepository.save(schedule);
        return "redirect:/admin";
    }

    @PostMapping("/schedules/{id}/delete")
    public String deleteSchedule(@PathVariable Long id) {
        scheduleRepository.deleteById(id);
        return "redirect:/admin";
    }
    // Открыть страницу редактирования расписания
    @GetMapping("/schedules/{id}/edit")
    public String editSchedulePage(@PathVariable Long id, Model model) {
        Schedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Расписание не найдено: " + id));
        model.addAttribute("schedule", schedule);
        return "edit-schedule";
    }

    // Сохранить изменения в расписании
    @PostMapping("/schedules/{id}/edit")
    public String updateSchedule(@PathVariable Long id,
                                 @RequestParam String type,
                                 @RequestParam String title,
                                 @RequestParam String content,
                                 @RequestParam(defaultValue = "1") Integer sortOrder) {
        scheduleRepository.findById(id).ifPresent(schedule -> {
            schedule.setType(type);
            schedule.setTitle(title);
            schedule.setContent(content);
            schedule.setSortOrder(sortOrder);
            scheduleRepository.save(schedule);
        });
        return "redirect:/admin";
    }
    // В конец класса AdminController добавьте метод модерации (удаления):
    @PostMapping("/requests/{id}/delete")
    public String deleteRequest(@PathVariable Long id) {
        requestRepository.deleteById(id);
        return "redirect:/admin";
    }
}
