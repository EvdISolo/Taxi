package com.example.OnlineMirniy.controller;

import com.example.OnlineMirniy.entity.RequestMessage;
import com.example.OnlineMirniy.entity.ServiceRequest;
import com.example.OnlineMirniy.repository.RequestMessageRepository;
import com.example.OnlineMirniy.repository.ServiceRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class RequestChatController {

    private final ServiceRequestRepository requestRepository;
    private final RequestMessageRepository messageRepository;

    // 1. Страница заявки со встроенным мини-чатом
    @GetMapping("/request/{id}")
    public String viewRequestChat(@PathVariable Long id, Model model) {
        ServiceRequest req = requestRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Заявка не найдена"));

        model.addAttribute("req", req);
        model.addAttribute("messages", messageRepository.findByRequestIdOrderByCreatedAtAsc(id));
        return "request-chat";
    }

    // 2. API для фоновой проверки статуса заказа (нужен для pollUpdates в чате)
    @GetMapping("/api/v1/requests/{id}/status")
    @ResponseBody
    public Map<String, String> getRequestStatus(@PathVariable Long id) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        return requestRepository.findById(id)
                .map(req -> Map.of(
                        "status", req.getStatus() != null ? req.getStatus() : "OPEN",
                        "takenByInfo", req.getTakenByInfo() != null ? req.getTakenByInfo() : "",
                        "expiresAt", req.getExpiresAt() != null ? req.getExpiresAt().format(fmt) : ""
                ))
                .orElse(Map.of("status", "CLOSED", "takenByInfo", "", "expiresAt", ""));
    }

    // 3. API для фонового обновления сообщений
    @GetMapping("/api/v1/requests/{id}/messages")
    @ResponseBody
    public List<Map<String, String>> getMessagesJson(@PathVariable Long id) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        return messageRepository.findByRequestIdOrderByCreatedAtAsc(id).stream()
                .map(m -> Map.of(
                        "senderName", m.getSenderName() != null ? m.getSenderName() : "Участник",
                        "senderRole", m.getSenderRole() != null ? m.getSenderRole() : "CLIENT",
                        "text", m.getText(),
                        "time", m.getCreatedAt() != null ? m.getCreatedAt().format(fmt) : ""
                ))
                .toList();
    }

    // 4. Отправка нового сообщения в чат
    @PostMapping("/api/v1/requests/{id}/messages")
    @ResponseBody
    public Map<String, String> sendMessage(@PathVariable Long id,
                                           @RequestParam String senderName,
                                           @RequestParam(defaultValue = "DRIVER") String senderRole,
                                           @RequestParam String text) {
        if (text != null && !text.isBlank()) {
            RequestMessage msg = new RequestMessage();
            msg.setRequestId(id);
            msg.setSenderName(senderName.isBlank() ? "Житель Мирного" : senderName.trim());
            msg.setSenderRole(senderRole);
            msg.setText(text.trim());
            msg.setCreatedAt(LocalDateTime.now());
            messageRepository.save(msg);
        }
        return Map.of("status", "ok");
    }

    // 5. Кнопка "Забрать заказ" (водитель/мастер фиксирует заказ за собой)
    @PostMapping("/request/{id}/take")
    public String takeRequest(@PathVariable Long id,
                              @RequestParam String driverInfo) {
        requestRepository.findById(id).ifPresent(req -> {
            // Защита от повторного перехвата, если заказ уже забрали
            if (!"TAKEN".equals(req.getStatus())) {
                req.setStatus("TAKEN");
                req.setTakenByInfo(driverInfo.trim());
                req.setExpiresAt(LocalDateTime.now().plusMinutes(15));
                requestRepository.save(req);

                // Системное сообщение без телефона заказчика
                RequestMessage sysMsg = new RequestMessage();
                sysMsg.setRequestId(id);
                sysMsg.setSenderName("Система");
                sysMsg.setSenderRole("SYSTEM");
                sysMsg.setText("✅ Заказ принят: " + driverInfo.trim());
                sysMsg.setCreatedAt(LocalDateTime.now());
                messageRepository.save(sysMsg);
            }
        });
        return "redirect:/request/" + id;
    }

    // 6. Кнопка "Завершить" (закрыть заявку для заказчика и водителя)
    @PostMapping("/request/{id}/close")
    public String closeRequest(@PathVariable Long id,
                               @RequestParam(required = false) String deviceId) {
        requestRepository.findById(id).ifPresent(req -> {
            boolean isOwner = req.getDeviceId() != null && req.getDeviceId().equals(deviceId);
            boolean isTaken = "TAKEN".equals(req.getStatus());

            if (isOwner || isTaken) {
                req.setStatus("CLOSED");
                req.setExpiresAt(LocalDateTime.now().minusMinutes(1));
                requestRepository.save(req);
            }
        });
        return "redirect:/rides";
    }

    // 7. Водитель отказывается от заказа (клиент не вышел / не отвечает) — возвращаем заказ на доску
    @PostMapping("/request/{id}/release")
    public String releaseRequest(@PathVariable Long id) {
        requestRepository.findById(id).ifPresent(req -> {
            if ("TAKEN".equals(req.getStatus())) {
                req.setStatus("OPEN");
                req.setTakenByInfo(null);
                // Даем заказу еще 10 минут на доске, чтобы его мог забрать другой водитель
                req.setExpiresAt(LocalDateTime.now().plusMinutes(10));
                requestRepository.save(req);

                RequestMessage sysMsg = new RequestMessage();
                sysMsg.setRequestId(id);
                sysMsg.setSenderName("Система");
                sysMsg.setSenderRole("SYSTEM");
                sysMsg.setText("⚠️ Водитель отменил подачу. Заказ снова открыт на доске.");
                sysMsg.setCreatedAt(LocalDateTime.now());
                messageRepository.save(sysMsg);
            }
        });
        return "redirect:/rides";
    }
}
