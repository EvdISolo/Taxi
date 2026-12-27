package com.example.OnlineMirniy.repository;

import com.example.OnlineMirniy.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    List<Schedule> findAllByOrderBySortOrderAsc();
}
