package com.example.demo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "user_sessions")
public class UserSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private Long chatId;

    @Enumerated(EnumType.STRING)
    private UserState state = UserState.MAIN_MENU;

    private Integer currentProfileIndex = 0;

    // ПОЛЕ tempProfile УДАЛЕНО

    public UserSession() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getChatId() { return chatId; }
    public void setChatId(Long chatId) { this.chatId = chatId; }

    public UserState getState() { return state; }
    public void setState(UserState state) { this.state = state; }

    public Integer getCurrentProfileIndex() { return currentProfileIndex; }
    public void setCurrentProfileIndex(Integer currentProfileIndex) { this.currentProfileIndex = currentProfileIndex; }
}