package com.example.lr_firebase;

import android.util.Log;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.auth.AuthResult;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.OnCompleteListener;
import androidx.annotation.NonNull;

/**
 * Singleton класс для управления всеми операциями Firebase
 * Обеспечивает централизованное управление аутентификацией и базой данных
 */
public class FirebaseManager {
    /**
     * Тег для логгирования
     */
    private static final String TAG = "FirebaseManager";

    /**
     * Единственный экземпляр класса (singleton pattern)
     */
    private static FirebaseManager instance;

    /**
     * Firebase Authentication instance
     */
    private FirebaseAuth auth;

    /**
     * Firebase Database reference
     */
    private DatabaseReference databaseReference;

    /**
     * Приватный конструктор для реализации singleton pattern
     * Инициализирует Firebase Auth и Database
     */
    private FirebaseManager() {
        try {
            auth = FirebaseAuth.getInstance();
            databaseReference = FirebaseDatabase.getInstance().getReference();
            Log.d(TAG, "FirebaseManager успешно инициализирован");
        } catch (Exception e) {
            Log.e(TAG, "Ошибка инициализации Firebase: " + e.getMessage());
        }
    }

    /**
     * Получение экземпляра FirebaseManager (singleton)
     * @return единственный экземпляр FirebaseManager
     */
    public static synchronized FirebaseManager getInstance() {
        if (instance == null) {
            instance = new FirebaseManager();
        }
        return instance;
    }

    /**
     * Проверка подключения к Firebase
     * @param callback колбек для возврата результата проверки подключения
     */
    public void checkFirebaseConnection(ConnectionCallback callback) {
        try {
            if (auth == null) {
                callback.onConnectionResult(false, "Firebase Auth не инициализирован");
                return;
            }

            // Простая проверка через получение текущего пользователя
            FirebaseUser currentUser = auth.getCurrentUser();
            if (currentUser != null) {
                callback.onConnectionResult(true, "Firebase подключен (пользователь авторизован)");
            } else {
                callback.onConnectionResult(true, "Firebase подключен (гостевой режим)");
            }

        } catch (Exception e) {
            callback.onConnectionResult(false, "Ошибка: " + e.getMessage());
        }
    }

    /**
     * Регистрация нового пользователя
     * @param email email пользователя
     * @param password пароль пользователя
     * @param name имя пользователя
     * @param listener обработчик завершения операции регистрации
     */
    public void registerUser(String email, String password, String name,
                             OnCompleteListener<AuthResult> listener) {
        if (auth != null) {
            auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(listener);
        }
    }

    /**
     * Авторизация пользователя
     * @param email email пользователя
     * @param password пароль пользователя
     * @param listener обработчик завершения операции авторизации
     */
    public void loginUser(String email, String password,
                          OnCompleteListener<AuthResult> listener) {
        if (auth != null) {
            auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(listener);
        }
    }

    /**
     * Сохранение данных пользователя в Firebase Database
     * @param userId уникальный идентификатор пользователя
     * @param name имя пользователя
     * @param email email пользователя
     */
    public void saveUserData(String userId, String name, String email) {
        try {
            if (databaseReference != null) {
                User user = new User(name, email);
                databaseReference.child("users").child(userId).setValue(user)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                Log.d(TAG, "Данные пользователя успешно сохранены");
                            } else {
                                Log.e(TAG, "Ошибка сохранения данных: " +
                                        (task.getException() != null ?
                                                task.getException().getMessage() : "unknown error"));
                            }
                        });
            }
        } catch (Exception e) {
            Log.e(TAG, "Ошибка при сохранении данных: " + e.getMessage());
        }
    }

    /**
     * Получение текущего авторизованного пользователя
     * @return FirebaseUser объект текущего пользователя или null если не авторизован
     */
    public FirebaseUser getCurrentUser() {
        return auth != null ? auth.getCurrentUser() : null;
    }

    /**
     * Получение экземпляра FirebaseAuth
     * @return FirebaseAuth instance
     */
    public FirebaseAuth getAuth() {
        return auth;
    }

    /**
     * Получение ссылки на базу данных
     * @return DatabaseReference для работы с Firebase Database
     */
    public DatabaseReference getDatabaseReference() {
        return databaseReference;
    }

    /**
     * Выход пользователя из системы
     */
    public void logout() {
        if (auth != null) {
            auth.signOut();
        }
    }

    /**
     * Интерфейс callback для проверки подключения к Firebase
     */
    public interface ConnectionCallback {
        /**
         * метод, вызываемый при получении результата проверки подключения
         * @param success true если подключение успешно, false в случае ошибки
         * @param message сообщение с деталями подключения или ошибки
         */
        void onConnectionResult(boolean success, String message);
    }
}