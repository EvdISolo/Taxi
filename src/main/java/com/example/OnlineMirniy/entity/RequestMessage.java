package com.example.OnlineMirniy.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "request_messages")
@Data
public class RequestMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long requestId; // ID заявки, к которой относится сообщение
    private String senderName; // Имя (например: "Водитель Иван" или "Автор заявки")
    private String senderRole; // "DRIVER" или "CLIENT"

    @Column(length = 1000)
    private String text;

    private LocalDateTime createdAt;
}
