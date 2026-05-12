package com.example.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "profiles")
public class Profile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private Long chatId;

    @Column(unique = true)
    private String telegramUsername;

    // Явно указываем nullable = true для всех полей анкеты
    @Column(nullable = true)
    private String name;

    @Column(nullable = true)
    private Integer age;

    @Enumerated(EnumType.STRING)
    @Column(nullable = true)
    private Sex sex;

    @Column(length = 1000, nullable = true)
    private String description;

    @Column(nullable = true)
    private String city;

    @Enumerated(EnumType.STRING)
    @Column(nullable = true)
    private Sex lookingFor;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ProfileStatus status = ProfileStatus.INCOMPLETE;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    @Column(nullable = true)
    private String photoFileId;

    @Column(nullable = false)
    private Boolean active = true;

    public Profile() {}

    // ================= GETTERS & SETTERS (Оставляем как были) =================
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getChatId() { return chatId; }
    public void setChatId(Long chatId) { this.chatId = chatId; }
    public String getTelegramUsername() { return telegramUsername; }
    public void setTelegramUsername(String telegramUsername) { this.telegramUsername = telegramUsername; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
    public Sex getSex() { return sex; }
    public void setSex(Sex sex) { this.sex = sex; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public Sex getLookingFor() { return lookingFor; }
    public void setLookingFor(Sex lookingFor) { this.lookingFor = lookingFor; }
    public ProfileStatus getStatus() { return status; }
    public void setStatus(ProfileStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public String getPhotoFileId() { return photoFileId; }
    public void setPhotoFileId(String photoFileId) { this.photoFileId = photoFileId; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public enum Sex {
        MALE("Мужской"), FEMALE("Женский");
        private final String displayName;
        Sex(String displayName) { this.displayName = displayName; }
        public String getDisplayName() { return displayName; }
    }

    public enum ProfileStatus {
        INCOMPLETE, COMPLETE, MODERATION, ACTIVE, BLOCKED
    }
}