package com.example.OnlineMirniy.controller;

import com.example.OnlineMirniy.entity.ServiceRequest;
import com.example.OnlineMirniy.repository.CategoryRepository;
import com.example.OnlineMirniy.repository.ServiceRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;


import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/requests")
@RequiredArgsConstructor
public class ServiceRequestController {

    private final ServiceRequestRepository requestRepository;
    private final CategoryRepository categoryRepository;
    private String contactPhone;
    private String deviceId;
    private Long userId; // ID авторизованного пользователя из таблицы app_users



    // 1. Получить все актуальные запросы (или отфильтровать по categoryId)
    @GetMapping
    public List<ServiceRequest> getActiveRequests(@RequestParam(required = false) Long categoryId) {
        LocalDateTime now = LocalDateTime.now();
        if (categoryId != null) {
            return requestRepository.findByCategoryIdAndExpiresAtAfterOrderByCreatedAtDesc(categoryId, now);
        }
        return requestRepository.findByExpiresAtAfterOrderByCreatedAtDesc(now);
    }

    // 2. Создать новый запрос (hoursToLive - сколько часов заявка актуальна: 2, 6 или 24)
    @PostMapping
    public ServiceRequest createRequest(@RequestBody ServiceRequest request,
                                        @RequestParam(defaultValue = "3") int hoursToLive) {
        request.setCreatedAt(LocalDateTime.now());

        // Ограничиваем срок жизни от 1 до 24 часов, чтобы лента не засорялась
        int validHours = Math.max(1, Math.min(hoursToLive, 24));
        request.setExpiresAt(LocalDateTime.now().plusHours(validHours));

        if (request.getRole() == null || request.getRole().isBlank()) {
            request.setRole("CLIENT");
        }

        // Подтягиваем название категории, если передан categoryId
        if (request.getCategoryId() != null && (request.getCategoryTitle() == null || request.getCategoryTitle().isBlank())) {
            categoryRepository.findById(request.getCategoryId())
                    .ifPresent(cat -> request.setCategoryTitle(cat.getTitle()));
        }
        if (request.getCategoryTitle() == null || request.getCategoryTitle().isBlank()) {
            request.setCategoryTitle("Срочный запрос");
        }

        return requestRepository.save(request);
    }

    // 3. Пользователь сам удаляет свою заявку ("Вопрос решён / Уехал")
    @DeleteMapping("/{id}")
    public void deleteOwnRequest(@PathVariable Long id, @RequestParam String deviceId) {
        requestRepository.findById(id).ifPresent(req -> {
            if (req.getDeviceId() != null && req.getDeviceId().equals(deviceId)) {
                requestRepository.delete(req);
            }
        });
    }
}
