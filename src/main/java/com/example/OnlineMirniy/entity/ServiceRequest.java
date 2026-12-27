package com.example.OnlineMirniy.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "service_requests")
@Data
public class ServiceRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long categoryId;
    private String categoryTitle;
    private String role;
    private String requestType;
    private String routeDirection;
    private String title;

    @Column(length = 1000)
    private String details;

    private String price; // Цена поездки или услуги (например: "250 ₽" или "По договорённости")
    private String contactPhone;
    private String deviceId;

    private String status;
    private String takenByInfo;

    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
}
