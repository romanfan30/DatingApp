package com.example.demo;

import com.example.demo.model.Profile;
import com.example.demo.model.Profile.ProfileStatus;
import com.example.demo.model.Profile.Sex;
import com.example.demo.model.UserSession;
import com.example.demo.model.UserState;
import com.example.demo.service.ProfileService;
import com.example.demo.service.UserSessionService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.objects.*;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardRemove;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.*;

@Component
public class TelegramBot extends TelegramLongPollingBot {

    @Value("${bot.name}")
    private String botName;

    @Value("${bot.token}")
    private String botToken;

    private final ProfileService profileService;
    private final UserSessionService sessionService;

    public TelegramBot(ProfileService profileService,
                       UserSessionService sessionService) {
        this.profileService = profileService;
        this.sessionService = sessionService;
    }

    @Override
    public void onUpdateReceived(Update update) {

        if (!update.hasMessage()) return;

        Message message = update.getMessage();
        Long chatId = message.getChatId();

        UserSession session = sessionService.getOrCreateSession(chatId);

        if (message.hasText()) {
            handleTextMessage(chatId, message.getText(), session);
        } else if (message.hasPhoto()) {
            handlePhotoMessage(chatId, message, session);
        }
    }

    private void handleTextMessage(Long chatId, String text, UserSession session) {

        if (text == null) return;

        text = text.trim();
        System.out.println("TEXT: " + text);

        // ===== Глобальные кнопки =====

        if (text.equals("/start") || text.equals("🏠 Главное меню")) {
            showMainMenu(chatId);
            return;
        }

        if (text.equals("👤 Создать анкету")) {
            startProfileCreation(chatId);
            return;
        }

        if (text.equals("👀 Смотреть анкеты")) {
            startViewingProfiles(chatId);
            return;
        }

        if (text.equals("📋 Моя анкета")) {
            showMyProfile(chatId);
            return;
        }

        if (text.equals("📝 Изменить профиль")) {
            showEditProfileMenu(chatId);
            return;
        }

        if (text.equals("➡️ Следующая")) {
            sessionService.incrementProfileIndex(chatId);
            showNextProfile(chatId);
            return;
        }

        // ===== Логика по состоянию =====

        UserState state = session.getState();

        switch (state) {
            case ENTERING_NAME -> handleNameInput(chatId, text);
            case ENTERING_AGE -> handleAgeInput(chatId, text);
            case ENTERING_SEX -> handleSexInput(chatId, text);
            case ENTERING_CITY -> handleCityInput(chatId, text);
            case ENTERING_DESCRIPTION -> handleDescriptionInput(chatId, text);
            case ENTERING_LOOKING_FOR -> handleLookingForInput(chatId, text);
            case EDITING_PROFILE -> handleEditingProfile(chatId, text);
            case ENTERING_PHOTO ->
                    sendMessage(chatId, "Пожалуйста, отправьте фото 📸");
            default ->
                    sendMessage(chatId, "Используйте кнопки меню 😊");
        }
    }

    // ================== МЕНЮ ==================

    private void showMainMenu(Long chatId) {

        Profile profile = profileService.findByChatId(chatId).orElse(null);

        List<List<String>> buttons = new ArrayList<>();

        if (profile == null || profile.getStatus() == ProfileStatus.INCOMPLETE) {
            buttons.add(List.of("👤 Создать анкету"));
        } else {
            buttons.add(List.of("👀 Смотреть анкеты"));
            buttons.add(List.of("📋 Моя анкета", "📝 Изменить профиль"));
        }

        sendMessageWithKeyboard(chatId,
                "🌟 Добро пожаловать!\n\nВыберите действие:",
                buttons);

        sessionService.updateState(chatId, UserState.MAIN_MENU);
    }

    // ================== СОЗДАНИЕ ПРОФИЛЯ ==================

    private void startProfileCreation(Long chatId) {

        Profile existing = profileService.findByChatId(chatId).orElse(null);

        if (existing != null && existing.getStatus() != ProfileStatus.INCOMPLETE) {
            sendMessage(chatId,
                    "У вас уже есть анкета. Используйте 'Изменить профиль'.");
            return;
        }

        if (existing == null) {
            profileService.createProfile(chatId);
        }

        sendMessage(chatId, "Как вас зовут?");
        sessionService.updateState(chatId, UserState.ENTERING_NAME);
    }

    private void handleNameInput(Long chatId, String name) {

        if (name.length() < 2) {
            sendMessage(chatId, "Имя слишком короткое. Попробуйте ещё раз:");
            return;
        }

        Profile profile = profileService.findByChatId(chatId).orElseThrow();
        profile.setName(name);
        profileService.updateProfile(profile);

        sendMessage(chatId, "Сколько вам лет?");
        sessionService.updateState(chatId, UserState.ENTERING_AGE);
    }

    private void handleAgeInput(Long chatId, String ageText) {

        try {
            int age = Integer.parseInt(ageText);

            if (age < 18 || age > 100) {
                sendMessage(chatId, "Возраст должен быть от 18 до 100.");
                return;
            }

            Profile profile = profileService.findByChatId(chatId).orElseThrow();
            profile.setAge(age);
            profileService.updateProfile(profile);

            sendMessageWithKeyboard(chatId,
                    "Укажите ваш пол:",
                    List.of(List.of("👨 Мужской", "👩 Женский")));

            sessionService.updateState(chatId, UserState.ENTERING_SEX);

        } catch (NumberFormatException e) {
            sendMessage(chatId, "Введите число.");
        }
    }

    private void handleSexInput(Long chatId, String text) {

        Sex sex = null;

        if (text.contains("Мужской")) sex = Sex.MALE;
        if (text.contains("Женский")) sex = Sex.FEMALE;

        if (sex == null) {
            sendMessage(chatId, "Выберите пол кнопкой.");
            return;
        }

        Profile profile = profileService.findByChatId(chatId).orElseThrow();
        profile.setSex(sex);
        profileService.updateProfile(profile);

        sendMessage(chatId, "Из какого вы города?");
        sessionService.updateState(chatId, UserState.ENTERING_CITY);
    }

    private void handleCityInput(Long chatId, String city) {

        Profile profile = profileService.findByChatId(chatId).orElseThrow();
        profile.setCity(city);
        profileService.updateProfile(profile);

        sendMessage(chatId, "Расскажите о себе:");
        sessionService.updateState(chatId, UserState.ENTERING_DESCRIPTION);
    }

    private void handleDescriptionInput(Long chatId, String desc) {

        Profile profile = profileService.findByChatId(chatId).orElseThrow();
        profile.setDescription(desc);
        profileService.updateProfile(profile);

        sendMessageWithKeyboard(chatId,
                "Кого вы ищете?",
                List.of(List.of("👨 Мужчин", "👩 Женщин")));

        sessionService.updateState(chatId, UserState.ENTERING_LOOKING_FOR);
    }

    private void handleLookingForInput(Long chatId, String text) {

        Sex lookingFor = null;

        if (text.contains("Мужчин")) lookingFor = Sex.MALE;
        if (text.contains("Женщин")) lookingFor = Sex.FEMALE;

        if (lookingFor == null) {
            sendMessage(chatId, "Выберите кнопкой.");
            return;
        }

        Profile profile = profileService.findByChatId(chatId).orElseThrow();
        profile.setLookingFor(lookingFor);
        profileService.updateProfile(profile);

        sendMessage(chatId, "Отправьте фото 📸");
        sessionService.updateState(chatId, UserState.ENTERING_PHOTO);
    }

    private void handlePhotoMessage(Long chatId, Message message, UserSession session) {

        if (session.getState() != UserState.ENTERING_PHOTO) return;

        PhotoSize photo = message.getPhoto()
                .stream()
                .max(Comparator.comparing(PhotoSize::getFileSize))
                .orElse(null);

        if (photo == null) return;

        Profile profile = profileService.findByChatId(chatId).orElseThrow();
        profile.setPhotoFileId(photo.getFileId());
        profile.setStatus(ProfileStatus.ACTIVE);
        profileService.updateProfile(profile);

        sendMessage(chatId, "✅ Анкета создана!");
        showMainMenu(chatId);
    }

    // ================== ПРОСМОТР АНКЕТ ==================

    private void startViewingProfiles(Long chatId) {
        sessionService.resetProfileIndex(chatId);
        showNextProfile(chatId);
    }

    private void showNextProfile(Long chatId) {

        List<Profile> profiles = profileService.getActiveProfiles(chatId);

        if (profiles.isEmpty()) {
            sendMessage(chatId, "Нет доступных анкет.");
            showMainMenu(chatId);
            return;
        }

        UserSession session = sessionService.getOrCreateSession(chatId);
        int index = session.getCurrentProfileIndex();

        if (index >= profiles.size()) {
            sendMessage(chatId, "Анкеты закончились.");
            showMainMenu(chatId);
            return;
        }

        Profile profile = profiles.get(index);

        String text = profile.getName() + ", " + profile.getAge() +
                "\n📍 " + profile.getCity() +
                "\n\n" + profile.getDescription();

        sendPhotoWithCaption(chatId,
                profile.getPhotoFileId(),
                text,
                List.of(List.of("➡️ Следующая", "🏠 Главное меню")));
    }

    // ================== ПРОФИЛЬ ==================

    private void showMyProfile(Long chatId) {

        Profile profile = profileService.findByChatId(chatId).orElse(null);

        if (profile == null || profile.getStatus() == ProfileStatus.INCOMPLETE) {
            sendMessage(chatId, "У вас нет анкеты.");
            return;
        }

        String text = "📋 Ваша анкета:\n\n" +
                "Имя: " + profile.getName() +
                "\nВозраст: " + profile.getAge() +
                "\nГород: " + profile.getCity() +
                "\n\nО себе:\n" + profile.getDescription();

        if (profile.getPhotoFileId() != null) {
            sendPhotoWithCaption(chatId,
                    profile.getPhotoFileId(),
                    text,
                    List.of(List.of("🏠 Главное меню")));
        } else {
            sendMessageWithKeyboard(chatId,
                    text,
                    List.of(List.of("🏠 Главное меню")));
        }
    }

    private void showEditProfileMenu(Long chatId) {

        sendMessageWithKeyboard(chatId,
                "Что хотите изменить?",
                List.of(
                        List.of("✏️ Имя"),
                        List.of("🎂 Возраст"),
                        List.of("📍 Город"),
                        List.of("📝 Описание"),
                        List.of("🏠 Главное меню")
                ));

        sessionService.updateState(chatId, UserState.EDITING_PROFILE);
    }

    private void handleEditingProfile(Long chatId, String text) {

        switch (text) {
            case "✏️ Имя" -> {
                sendMessage(chatId, "Введите новое имя:");
                sessionService.updateState(chatId, UserState.ENTERING_NAME);
            }
            case "🎂 Возраст" -> {
                sendMessage(chatId, "Введите новый возраст:");
                sessionService.updateState(chatId, UserState.ENTERING_AGE);
            }
            case "📍 Город" -> {
                sendMessage(chatId, "Введите новый город:");
                sessionService.updateState(chatId, UserState.ENTERING_CITY);
            }
            case "📝 Описание" -> {
                sendMessage(chatId, "Введите новое описание:");
                sessionService.updateState(chatId, UserState.ENTERING_DESCRIPTION);
            }
            case "🏠 Главное меню" -> showMainMenu(chatId);
            default -> sendMessage(chatId, "Выберите пункт меню.");
        }
    }

    // ================== ОТПРАВКА ==================

    private void sendMessage(Long chatId, String text) {

        SendMessage message = new SendMessage(chatId.toString(), text);
        message.setReplyMarkup(new ReplyKeyboardRemove(true));

        try {
            execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    private void sendMessageWithKeyboard(Long chatId,
                                         String text,
                                         List<List<String>> buttons) {

        SendMessage message = new SendMessage(chatId.toString(), text);
        message.setReplyMarkup(getKeyboard(buttons));

        try {
            execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    private void sendPhotoWithCaption(Long chatId,
                                      String fileId,
                                      String caption,
                                      List<List<String>> buttons) {

        SendPhoto photo = new SendPhoto();
        photo.setChatId(chatId.toString());
        photo.setPhoto(new InputFile(fileId));
        photo.setCaption(caption);
        photo.setReplyMarkup(getKeyboard(buttons));

        try {
            execute(photo);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    private ReplyKeyboardMarkup getKeyboard(List<List<String>> buttons) {

        ReplyKeyboardMarkup markup = new ReplyKeyboardMarkup();
        List<KeyboardRow> rows = new ArrayList<>();

        for (List<String> rowButtons : buttons) {
            KeyboardRow row = new KeyboardRow();
            row.addAll(rowButtons);
            rows.add(row);
        }

        markup.setKeyboard(rows);
        markup.setResizeKeyboard(true);
        return markup;
    }

    @Override
    public String getBotUsername() {
        return botName;
    }

    @Override
    public String getBotToken() {
        return botToken;
    }
}