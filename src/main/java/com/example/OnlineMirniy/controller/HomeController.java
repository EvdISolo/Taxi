package com.example.OnlineMirniy.controller;

import com.example.OnlineMirniy.entity.AppUser;
import com.example.OnlineMirniy.entity.Business;
import com.example.OnlineMirniy.entity.Category;
import com.example.OnlineMirniy.entity.ServiceRequest;
import com.example.OnlineMirniy.repository.*;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final CategoryRepository categoryRepository;
    private final BusinessRepository businessRepository;
    private final ScheduleRepository scheduleRepository;
    private final ServiceRequestRepository requestRepository;
    private final AppUserRepository userRepository;

    @GetMapping("/")
    public String rootRedirect(@RequestParam(required = false) String code,
                               @RequestParam(required = false) String device_id,
                               @RequestParam(required = false) String state) {
        if (code != null && !code.isBlank() && device_id != null && !device_id.isBlank()) {
            String query = "?code=" + URLEncoder.encode(code, StandardCharsets.UTF_8)
                    + "&device_id=" + URLEncoder.encode(device_id, StandardCharsets.UTF_8);
            if (state != null && !state.isBlank()) {
                query += "&state=" + URLEncoder.encode(state, StandardCharsets.UTF_8);
            }
            return "redirect:/profile" + query;
        }
        return "redirect:/rides";
    }
    @GetMapping("/privacy")
    public String privacyPage() {
        return "privacy";
    }

    @GetMapping("/services")
    public String index(@RequestParam(required = false) Long categoryId,
                        @RequestParam(required = false) String q,
                        @RequestParam(required = false, defaultValue = "false") boolean onlyFreeSlots,
                        Model model) {

        LocalDateTime now = LocalDateTime.now();

        List<Category> categories = categoryRepository.findAllByOrderBySortOrderAsc();
        model.addAttribute("categories", categories);
        model.addAttribute("schedules", scheduleRepository.findAllByOrderBySortOrderAsc());

        int activeRidesCount = requestRepository
                .findByRequestTypeAndStatusAndExpiresAtAfterOrderByCreatedAtDesc("RIDE", "OPEN", now).size();
        model.addAttribute("activeRidesCount", activeRidesCount);

        List<ServiceRequest> serviceRequests = requestRepository
                .findByStatusAndExpiresAtAfterOrderByCreatedAtDesc("OPEN", now).stream()
                .filter(r -> !"RIDE".equals(r.getRequestType()))
                .toList();
        model.addAttribute("requests", serviceRequests);

        List<Business> businesses;
        String listTitle = "Все услуги и мастера Мирного";

        if (q != null && !q.isBlank()) {
            businesses = businessRepository.search(q.trim());
            listTitle = "Результаты поиска: «" + q.trim() + "»";
        } else if (onlyFreeSlots) {
            businesses = businessRepository.findByIsActiveTrueAndFreeSlotUntilAfterOrderByIsVipDesc(now);
            listTitle = "✂️ Свободно прямо сейчас / сегодня";
        } else if (categoryId != null) {
            businesses = businessRepository.findByCategoryIdAndIsActiveTrueOrderByIsVipDescNameAsc(categoryId);
            listTitle = categories.stream()
                    .filter(c -> c.getId().equals(categoryId))
                    .map(Category::getTitle)
                    .findFirst()
                    .orElse("Категория");
        } else {
            businesses = businessRepository.findAll().stream()
                    .filter(b -> Boolean.TRUE.equals(b.getIsActive()))
                    .sorted((b1, b2) -> Boolean.compare(Boolean.TRUE.equals(b2.getIsVip()), Boolean.TRUE.equals(b1.getIsVip())))
                    .toList();
        }

        model.addAttribute("businesses", businesses);
        model.addAttribute("listTitle", listTitle);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("searchQuery", q);
        model.addAttribute("onlyFreeSlots", onlyFreeSlots);

        return "index";
    }
    @GetMapping("/rides")
    public String ridesPage(@RequestParam(required = false) String dir,
                            @RequestParam(required = false) String q,
                            HttpSession session,
                            Model model) {

        Long userId = (Long) session.getAttribute("userId");
        if (userId != null) {
            userRepository.findById(userId).ifPresent(user -> model.addAttribute("currentUser", user));
        }

        LocalDateTime now = LocalDateTime.now();
        List<ServiceRequest> rides;

        if (q != null && !q.isBlank()) {
            rides = requestRepository.searchOpenRides(q.trim(), now);
        } else if (dir != null && !dir.isBlank()) {
            rides = requestRepository.findByRequestTypeAndRouteDirectionAndStatusAndExpiresAtAfterOrderByCreatedAtDesc(
                    "RIDE", dir, "OPEN", now);
        } else {
            rides = requestRepository.findByRequestTypeAndStatusAndExpiresAtAfterOrderByCreatedAtDesc(
                    "RIDE", "OPEN", now);
        }

        List<ServiceRequest> recentCompleted = requestRepository.findAll().stream()
                .filter(r -> "RIDE".equals(r.getRequestType()))
                .filter(r -> "TAKEN".equals(r.getStatus()) || "CLOSED".equals(r.getStatus()))
                .filter(r -> r.getCreatedAt() != null && r.getCreatedAt().isAfter(now.minusHours(24)))
                .sorted((a, b) -> b.getId().compareTo(a.getId()))
                .limit(5)
                .toList();

        model.addAttribute("rides", rides);
        model.addAttribute("completedRides", recentCompleted);
        model.addAttribute("selectedDir", dir);
        model.addAttribute("searchQuery", q);
        return "rides";
    }

    @PostMapping("/rides/create")
    public String createRide(@RequestParam(defaultValue = "CLIENT") String role,
                             @RequestParam(defaultValue = "CITY") String routeDirection,
                             @RequestParam String title,
                             @RequestParam(required = false) String price,
                             @RequestParam(required = false) String details,
                             @RequestParam(required = false) String contactPhone,
                             @RequestParam(required = false) String deviceId,
                             @RequestParam(defaultValue = "2") int hoursToLive,
                             HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/profile";
        }

        AppUser user = userRepository.findById(userId).orElse(null);
        if (user == null || user.isBlocked()) {
            session.invalidate();
            return "redirect:/profile";
        }

        String finalPhone = (contactPhone != null && !contactPhone.isBlank())
                ? contactPhone.trim()
                : (user.getPhone() != null ? user.getPhone().trim() : "");

        if (finalPhone.isBlank()) {
            return "redirect:/profile";
        }

        if (user.getPhone() == null || user.getPhone().isBlank()) {
            user.setPhone(finalPhone);
            userRepository.save(user);
        }

        ServiceRequest ride = new ServiceRequest();
        ride.setRequestType("RIDE");
        ride.setCategoryTitle("Поездка / Попутчики");
        ride.setRole(role);
        ride.setRouteDirection(routeDirection);
        ride.setTitle(title.trim());
        ride.setUserId(user.getId());

        if (price != null && !price.isBlank()) {
            String cleanPrice = price.trim();
            ride.setPrice(cleanPrice.matches("\\d+") ? cleanPrice + " ₽" : cleanPrice);
        } else {
            ride.setPrice("По договорённости");
        }

        String baseDetails = (details != null && !details.isBlank()) ? details.trim() : "Выезд прямо сейчас";
        if ("MASTER".equals(role) && user.getCarInfo() != null && !user.getCarInfo().isBlank()) {
            baseDetails = "🚘 " + user.getCarInfo() + " • " + baseDetails;
        }

        ride.setDetails(baseDetails);
        ride.setContactPhone(finalPhone);
        ride.setDeviceId(deviceId);
        ride.setStatus("OPEN");
        ride.setCreatedAt(LocalDateTime.now());

        if ("CITY".equals(routeDirection)) {
            ride.setExpiresAt(LocalDateTime.now().plusMinutes(15));
        } else {
            ride.setExpiresAt(LocalDateTime.now().plusHours(Math.max(1, Math.min(hoursToLive, 24))));
        }

        ServiceRequest saved = requestRepository.save(ride);
        return "redirect:/request/" + saved.getId();
    }

    @PostMapping("/requests/create")
    public String createPublicRequest(@RequestParam(required = false) Long categoryId,
                                      @RequestParam(defaultValue = "CLIENT") String role,
                                      @RequestParam String title,
                                      @RequestParam(required = false) String details,
                                      @RequestParam(required = false) String contactPhone,
                                      @RequestParam(required = false) String deviceId,
                                      @RequestParam(defaultValue = "3") int hoursToLive) {

        ServiceRequest req = new ServiceRequest();
        req.setRequestType("SERVICE");
        req.setCategoryId(categoryId);
        req.setRole(role);
        req.setTitle(title.trim());
        req.setDetails(details);
        req.setContactPhone(contactPhone != null ? contactPhone.trim() : "");
        req.setDeviceId(deviceId);
        req.setStatus("OPEN");
        req.setCreatedAt(LocalDateTime.now());
        req.setExpiresAt(LocalDateTime.now().plusHours(Math.max(1, Math.min(hoursToLive, 24))));

        if (categoryId != null) {
            categoryRepository.findById(categoryId)
                    .ifPresent(c -> req.setCategoryTitle(c.getTitle()));
        } else {
            req.setCategoryTitle("Срочный запрос");
        }

        ServiceRequest saved = requestRepository.save(req);
        return "redirect:/request/" + saved.getId();
    }

    @GetMapping("/api/v1/rides/open")
    @ResponseBody
    public List<Map<String, Object>> getOpenRidesJson(@RequestParam(required = false) String dir) {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");

        List<ServiceRequest> rides = (dir != null && !dir.isBlank())
                ? requestRepository.findByRequestTypeAndRouteDirectionAndStatusAndExpiresAtAfterOrderByCreatedAtDesc(
                "RIDE", dir, "OPEN", now)
                : requestRepository.findByRequestTypeAndStatusAndExpiresAtAfterOrderByCreatedAtDesc(
                "RIDE", "OPEN", now);

        return rides.stream()
                .map(r -> Map.<String, Object>of(
                        "id", r.getId(),
                        "role", r.getRole() != null ? r.getRole() : "CLIENT",
                        "title", r.getTitle() != null ? r.getTitle() : "",
                        "price", r.getPrice() != null ? r.getPrice() : "По договорённости",
                        "details", r.getDetails() != null ? r.getDetails() : "",
                        "expiresAt", r.getExpiresAt() != null ? r.getExpiresAt().format(fmt) : ""
                ))
                .toList();
    }
}
