package com.example.lr_firebase;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.AuthResult;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseUser;
import androidx.annotation.NonNull;

/**
 * Активность для регистрации новых пользователей
 * Создает новую учетную запись и сохраняет данные в Firebase
 */
public class RegisterActivity extends AppCompatActivity {

    private EditText editTextName, editTextEmail, editTextPassword;
    private Button buttonRegister;
    private FirebaseManager firebaseManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        firebaseManager = FirebaseManager.getInstance();
        initViews();
        setupClickListeners();
    }

    /**
     * Инициализация View элементов
     */
    private void initViews() {
        editTextName = findViewById(R.id.editTextName);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonRegister = findViewById(R.id.buttonRegister);
    }

    /**
     * Настройка обработчиков нажатий
     */
    private void setupClickListeners() {
        buttonRegister.setOnClickListener(v -> registerUser());
    }

    /**
     * Регистрация нового пользователя
     */
    private void registerUser() {
        String name = editTextName.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        // Проверка на заполнение полей
        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        // Проверка на длину пароля, не менее 6 символов
        if (password.length() < 6) {
            Toast.makeText(this, "Пароль должен содержать минимум 6 символов", Toast.LENGTH_SHORT).show();
            return;
        }

        buttonRegister.setEnabled(false);
        buttonRegister.setText("Регистрация...");

        firebaseManager.registerUser(email, password, name,
                new OnCompleteListener<>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        buttonRegister.setEnabled(true);
                        buttonRegister.setText("Зарегистрироваться");

                        if (task.isSuccessful()) {
                            FirebaseUser user = firebaseManager.getCurrentUser();
                            if (user != null) {
                                // Сохранение данных пользователя в базу данных
                                firebaseManager.saveUserData(user.getUid(), name, email);
                                Toast.makeText(RegisterActivity.this,
                                        "Регистрация успешна!", Toast.LENGTH_SHORT).show();
                                // Возврат к экрану входа после успешной регистрации
                                finish();
                            }
                        } else {
                            String error = task.getException() != null ?
                                    task.getException().getMessage() : "Неизвестная ошибка";
                            Toast.makeText(RegisterActivity.this,
                                    "Ошибка регистрации: " + error,
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }
}