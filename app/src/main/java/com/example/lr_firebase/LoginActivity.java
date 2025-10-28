package com.example.lr_firebase;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.AuthResult;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import androidx.annotation.NonNull;

/**
 * Активность для авторизации пользователя в системе
 * Предоставляет интерфейс ввода email и пароля, проверяет подключение к Firebase
 */
public class LoginActivity extends AppCompatActivity {

    /**
     * Поля ввода email и пароля
     */
    private EditText editTextEmail, editTextPassword;

    /**
     * Кнопка выполнения авторизации
     */
    private Button buttonLogin;

    /**
     * TextView для перехода к регистрации и отображения статуса подключения
     */
    private TextView textViewRegister, textViewStatus;

    /**
     * Менеджер для работы с Firebase
     */
    private FirebaseManager firebaseManager;

    /**
     * Метод инициализации активности
     * @param savedInstanceState сохраненное состояние активности
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        Log.d("LoginActivity", "onCreate started");

        try {
            firebaseManager = FirebaseManager.getInstance();

            // Проверка авторизации - если пользователь уже вошел в систему,
            // перенаправляем на главный экран
            if (firebaseManager.getCurrentUser() != null) {
                Log.d("LoginActivity", "User already logged in, redirecting to MainActivity");
                startActivity(new Intent(this, MainActivity.class));
                finish();
                return;
            }

            initViews();
            setupClickListeners();
            checkFirebaseConnection();

        } catch (Exception e) {
            Log.e("LoginActivity", "Error in onCreate: " + e.getMessage());
            Toast.makeText(this, "Ошибка инициализации: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Инициализация View элементов layout
     * Привязывает переменные к элементам пользовательского интерфейса
     */
    private void initViews() {
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonLogin = findViewById(R.id.buttonLogin);
        textViewRegister = findViewById(R.id.textViewRegister);
        textViewStatus = findViewById(R.id.textViewStatus);
    }

    /**
     * Настройка обработчиков кликов для кнопок
     * Устанавливает обработчики для кнопки входа и перехода к регистрации
     */
    private void setupClickListeners() {
        buttonLogin.setOnClickListener(v -> loginUser());

        textViewRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    /**
     * Проверка подключения к Firebase
     * Обновляет textViewStatus с результатом проверки подключения
     * Изменяет цвет текста в зависимости от успешности подключения
     */
    private void checkFirebaseConnection() {
        textViewStatus.setText("Проверка подключения...");
        if (firebaseManager != null) {
            firebaseManager.checkFirebaseConnection(new FirebaseManager.ConnectionCallback() {
                @Override
                public void onConnectionResult(boolean success, String message) {
                    runOnUiThread(() -> {
                        textViewStatus.setText(message);
                        textViewStatus.setTextColor(success ?
                                getColor(android.R.color.holo_green_dark) :
                                getColor(android.R.color.holo_red_dark));
                    });
                }
            });
        } else {
            textViewStatus.setText("FirebaseManager не инициализирован");
            textViewStatus.setTextColor(getColor(android.R.color.holo_red_dark));
        }
    }

    /**
     * Выполнение авторизации пользователя
     */
    private void loginUser() {
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        // Валидация введенных данных
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "Пароль должен содержать минимум 6 символов", Toast.LENGTH_SHORT).show();
            return;
        }

        // Блокировка UI на время выполнения запроса
        buttonLogin.setEnabled(false);
        buttonLogin.setText("Вход...");

        // Вызов метода авторизации FirebaseManager
        firebaseManager.loginUser(email, password, new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                // Восстановление состояния UI
                buttonLogin.setEnabled(true);
                buttonLogin.setText("Войти");

                if (task.isSuccessful()) {
                    Toast.makeText(LoginActivity.this, "Успешный вход!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(LoginActivity.this, MainActivity.class));
                    finish();
                } else {
                    String error = task.getException() != null ?
                            task.getException().getMessage() : "Неизвестная ошибка";
                    Toast.makeText(LoginActivity.this,
                            "Ошибка входа: " + error,
                            Toast.LENGTH_LONG).show();
                }
            }
        });
    }
}