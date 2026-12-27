package com.example.OnlineMirniy.repository;

import com.example.OnlineMirniy.entity.RequestMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RequestMessageRepository extends JpaRepository<RequestMessage, Long> {
    List<RequestMessage> findByRequestIdOrderByCreatedAtAsc(Long requestId);
    long countByRequestId(Long requestId);
}
