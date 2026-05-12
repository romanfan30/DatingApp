package com.example.demo.service;

import com.example.demo.model.Profile;
import com.example.demo.model.Profile.ProfileStatus;
import com.example.demo.repository.ProfileRepository;  // ← ЭТОТ ИМПОРТ
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ProfileService {

    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    public Optional<Profile> findByChatId(Long chatId) {
        return profileRepository.findByChatId(chatId);
    }

    @Transactional
    public Profile createProfile(Long chatId) {
        Profile profile = new Profile();
        profile.setChatId(chatId);
        profile.setStatus(ProfileStatus.INCOMPLETE);
        profile.setCreatedAt(LocalDateTime.now());
        profile.setUpdatedAt(LocalDateTime.now());
        return profileRepository.save(profile);
    }

    @Transactional
    public Profile updateProfile(Profile profile) {
        profile.setUpdatedAt(LocalDateTime.now());
        return profileRepository.save(profile);
    }

    public List<Profile> getActiveProfiles(Long excludeChatId) {
        return profileRepository.findActiveProfilesExcludingUser(excludeChatId, ProfileStatus.ACTIVE);
    }

    public boolean isProfileComplete(Profile profile) {
        return profile.getName() != null &&
                profile.getAge() != null &&
                profile.getSex() != null &&
                profile.getCity() != null &&
                profile.getDescription() != null &&
                profile.getLookingFor() != null &&
                profile.getPhotoFileId() != null;
    }
}