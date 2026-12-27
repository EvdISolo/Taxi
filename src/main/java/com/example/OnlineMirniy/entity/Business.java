package com.example.OnlineMirniy.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "businesses")
@Data
public class Business {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long categoryId;
    private String name;

    @Column(length = 2000)
    private String description;

    private String phone;
    private String vkLink;
    private String whatsappLink;
    private String address;
    private String workHours;
    private String tags;

    private String freeSlotText;
    private LocalDateTime freeSlotUntil;

    private Boolean isVip;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
