package com.example.demo.repository;

import com.example.demo.model.Profile;
import com.example.demo.model.Profile.ProfileStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProfileRepository extends JpaRepository<Profile, Long> {
    Optional<Profile> findByChatId(Long chatId);

    @Query("SELECT p FROM Profile p WHERE p.status = :status AND p.active = true AND p.chatId != :excludeChatId")
    List<Profile> findActiveProfilesExcludingUser(@Param("excludeChatId") Long excludeChatId,
                                                  @Param("status") ProfileStatus status);
}