package com.example.demo.service;

import com.example.demo.model.UserSession;
import com.example.demo.model.UserState;
import com.example.demo.repository.UserSessionRepository;  // ← ЭТОТ ИМПОРТ
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserSessionService {

    private final UserSessionRepository sessionRepository;

    public UserSessionService(UserSessionRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    public UserSession getOrCreateSession(Long chatId) {
        return sessionRepository.findByChatId(chatId)
                .orElseGet(() -> {
                    UserSession session = new UserSession();
                    session.setChatId(chatId);
                    session.setState(UserState.MAIN_MENU);
                    return sessionRepository.save(session);
                });
    }

    @Transactional
    public void updateState(Long chatId, UserState state) {
        UserSession session = getOrCreateSession(chatId);
        session.setState(state);
        sessionRepository.save(session);
    }

    @Transactional
    public void resetProfileIndex(Long chatId) {
        UserSession session = getOrCreateSession(chatId);
        session.setCurrentProfileIndex(0);
        sessionRepository.save(session);
    }

    @Transactional
    public void incrementProfileIndex(Long chatId) {
        UserSession session = getOrCreateSession(chatId);
        session.setCurrentProfileIndex(session.getCurrentProfileIndex() + 1);
        sessionRepository.save(session);
    }
}