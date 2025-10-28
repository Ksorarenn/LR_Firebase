package com.example.lr_firebase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Модель данных пользователя для Firebase Realtime Database
 * Содержит информацию о имени, email и дате регистрации пользователя
 */
public class User {
    private String name;
    private String email;
    private String registrationDate;

    /**
     * Пустой конструктор обязателен для корректной работы Firebase
     */
    public User() {}

    /**
     * Конструктор для создания нового пользователя
     * @param name имя пользователя
     * @param email email пользователя
     */
    public User(String name, String email) {
        this.name = name;
        this.email = email;
        // Устанавливаем текущую дату в формате "dd.MM.yyyy HH:mm"
        this.registrationDate = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
                .format(new Date());
    }

    // Геттеры и сеттеры
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getRegistrationDate() { return registrationDate; }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setRegistrationDate(String registrationDate) {
        this.registrationDate = registrationDate;
    }
}