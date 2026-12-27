package com.example.OnlineMirniy.repository;

import com.example.OnlineMirniy.entity.Business;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface BusinessRepository extends JpaRepository<Business, Long> {

    List<Business> findByCategoryIdAndIsActiveTrueOrderByIsVipDescNameAsc(Long categoryId);

    List<Business> findByIsActiveTrueAndFreeSlotUntilAfterOrderByIsVipDesc(LocalDateTime now);

    @Query("SELECT b FROM Business b WHERE b.isActive = true AND (" +
            "LOWER(b.name) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
            "LOWER(b.description) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
            "LOWER(b.tags) LIKE LOWER(CONCAT('%', :q, '%'))) " +
            "ORDER BY b.isVip DESC, b.name ASC")
    List<Business> search(@Param("q") String query);
}
