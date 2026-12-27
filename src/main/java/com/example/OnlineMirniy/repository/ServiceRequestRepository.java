package com.example.OnlineMirniy.repository;

import com.example.OnlineMirniy.entity.ServiceRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long> {

    List<ServiceRequest> findByExpiresAtAfterOrderByCreatedAtDesc(LocalDateTime now);

    List<ServiceRequest> findByCategoryIdAndExpiresAtAfterOrderByCreatedAtDesc(Long categoryId, LocalDateTime now);

    List<ServiceRequest> findByStatusAndExpiresAtAfterOrderByCreatedAtDesc(String status, LocalDateTime now);

    List<ServiceRequest> findByRequestTypeAndStatusAndExpiresAtAfterOrderByCreatedAtDesc(
            String requestType, String status, LocalDateTime now);

    List<ServiceRequest> findByRequestTypeAndRouteDirectionAndStatusAndExpiresAtAfterOrderByCreatedAtDesc(
            String requestType, String routeDirection, String status, LocalDateTime now);

    @Query("SELECT r FROM ServiceRequest r WHERE r.requestType = 'RIDE' AND r.status = 'OPEN' AND r.expiresAt > :now AND (" +
            "LOWER(r.title) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
            "LOWER(r.details) LIKE LOWER(CONCAT('%', :q, '%'))) " +
            "ORDER BY r.createdAt DESC")
    List<ServiceRequest> searchOpenRides(@Param("q") String query, @Param("now") LocalDateTime now);
}
