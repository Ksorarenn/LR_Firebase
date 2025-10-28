package com.example.lr_firebase;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Главная активность приложения, отображающая информацию о пользователе
 * и предоставляющая функционал выхода из системы
 */
public class MainActivity extends AppCompatActivity {

    /**
     * TextView для отображения информации о текущем пользователе
     */
    private TextView textViewUserInfo;

    /**
     * Кнопка для выполнения выхода из системы
     */
    private Button buttonLogout;

    /**
     * Менеджер для работы с Firebase Authentication и Database
     */
    private FirebaseManager firebaseManager;

    /**
     * Метод инициализации активности
     * @param savedInstanceState сохраненное состояние активности, если есть
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Log.d("MainActivity", "onCreate started");

        // Получаем экземпляр FirebaseManager (singleton)
        firebaseManager = FirebaseManager.getInstance();

        // Проверка авторизации пользователя
        // Если пользователь не авторизован, перенаправляем на экран логина
        if (firebaseManager.getCurrentUser() == null) {
            Toast.makeText(this, "Пользователь не авторизован", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // Инициализация пользовательского интерфейса
        initViews();
        // Настройка обработчиков событий
        setupClickListeners();
        // Отображение информации о пользователе
        showUserInfo();
    }

    /**
     * Инициализация View элементов layout
     * Привязывает переменные к элементам пользовательского интерфейса
     */
    private void initViews() {
        textViewUserInfo = findViewById(R.id.textViewUserInfo);
        buttonLogout = findViewById(R.id.buttonLogout);
    }

    /**
     * Настройка обработчиков кликов для кнопок
     * Устанавливает обработчик для кнопки выхода из системы
     */
    private void setupClickListeners() {
        buttonLogout.setOnClickListener(v -> logoutUser());
    }

    /**
     * Отображение информации о текущем пользователе
     * Форматирует и показывает email и UID пользователя в TextView
     */
    private void showUserInfo() {
        if (firebaseManager.getCurrentUser() != null) {
            String userInfo = "Email: " + firebaseManager.getCurrentUser().getEmail() +
                    "\nUID: " + firebaseManager.getCurrentUser().getUid();
            textViewUserInfo.setText(userInfo);
        }
    }

    /**
     * Выполнение выхода пользователя из системы
     */
    private void logoutUser() {
        firebaseManager.logout();
        Toast.makeText(this, "Вы вышли из системы", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}