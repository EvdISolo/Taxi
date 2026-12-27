package com.example.OnlineMirniy.entity;



import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "schedules")
@Data
public class Schedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String type; // BUS (автобусы), EMERGENCY (экстренные), INFO (учреждения)
    private String title;

    @Column(length = 3000)
    private String content;

    private Integer sortOrder;
}
