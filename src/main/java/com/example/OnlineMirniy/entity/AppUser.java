package com.example.OnlineMirniy.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "app_users")
@Data
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String vkId; // Уникальный ID пользователя из ВКонтакте

    private String fullName; // Имя и фамилия из ВК
    private String avatarUrl; // Ссылка на фото профиля из ВК

    private String phone; // Контактный телефон (заполняется 1 раз в ЛК)
    private String carInfo; // Марка, цвет и госномер авто (для водителей)

    private boolean blocked = false; // Флаг блокировки нарушителей/спамеров
    private LocalDateTime createdAt;
}
