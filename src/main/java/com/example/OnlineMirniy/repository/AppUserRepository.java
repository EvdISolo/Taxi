package com.example.OnlineMirniy.repository;

import com.example.OnlineMirniy.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByVkId(String vkId);
}
