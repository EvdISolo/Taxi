package com.example.OnlineMirniy.controller;

import com.example.OnlineMirniy.entity.AppUser;
import com.example.OnlineMirniy.repository.AppUserRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class ProfileController {

    private final AppUserRepository userRepository;

    // 1. Открыть страницу Личного кабинета (/profile)
    @GetMapping("/profile")
    public String viewProfile(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId != null) {
            userRepository.findById(userId).ifPresent(user -> model.addAttribute("user", user));
        }
        return "profile";
    }

    // 2. Принять данные после входа через кнопку VK ID (создаёт или находит пользователя)
    @PostMapping("/api/v1/auth/vk")
    @ResponseBody
    public Map<String, Object> loginWithVk(@RequestBody Map<String, String> payload, HttpSession session) {
        String vkId = payload.get("vkId");
        String fullName = payload.getOrDefault("fullName", "Житель Мирного");
        String avatarUrl = payload.getOrDefault("avatarUrl", "");

        if (vkId == null || vkId.isBlank()) {
            return Map.of("status", "error", "message", "Не получен ID ВКонтакте");
        }

        AppUser user = userRepository.findByVkId(vkId).orElseGet(() -> {
            AppUser newUser = new AppUser();
            newUser.setVkId(vkId);
            newUser.setCreatedAt(LocalDateTime.now());
            return newUser;
        });

        // Обновляем имя и аватарку из ВК при каждом входе
        user.setFullName(fullName);
        if (!avatarUrl.isBlank()) {
            user.setAvatarUrl(avatarUrl);
        }
        user = userRepository.save(user);

        if (user.isBlocked()) {
            return Map.of("status", "blocked", "message", "Ваш аккаунт заблокирован за нарушение правил сервиса.");
        }

        // Запоминаем пользователя в сессии браузера
        session.setAttribute("userId", user.getId());
        return Map.of("status", "ok");
    }

    // 3. Сохранить телефон и автомобиль водителя в Личном кабинете
    @PostMapping("/profile/save")
    public String saveProfile(@RequestParam String phone,
                              @RequestParam(required = false) String carInfo,
                              HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId != null) {
            userRepository.findById(userId).ifPresent(user -> {
                user.setPhone(phone.trim());
                user.setCarInfo(carInfo != null ? carInfo.trim() : "");
                userRepository.save(user);
            });
        }
        return "redirect:/profile?saved=true";
    }

    // 4. Выйти из аккаунта
    @PostMapping("/profile/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/rides";
    }
}
