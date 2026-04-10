package com.example.firebasebt;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.firebasebt.data.FirebaseRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText emailInput;
    private TextInputEditText passwordInput;
    private ProgressBar progressBar;

    private FirebaseRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        repository = FirebaseRepository.getInstance();

        emailInput = findViewById(R.id.inputEmail);
        passwordInput = findViewById(R.id.inputPassword);
        progressBar = findViewById(R.id.progressLogin);
        MaterialButton loginButton = findViewById(R.id.btnLogin);
        MaterialButton registerButton = findViewById(R.id.btnRegister);

        loginButton.setOnClickListener(v -> handleAuth(true));
        registerButton.setOnClickListener(v -> handleAuth(false));
    }

    private void handleAuth(boolean isLogin) {
        String email = emailInput.getText() == null ? "" : emailInput.getText().toString().trim();
        String password = passwordInput.getText() == null ? "" : passwordInput.getText().toString().trim();

        if (!isValid(email, password)) {
            return;
        }

        progressBar.setVisibility(android.view.View.VISIBLE);

        FirebaseRepository.OperationCallback callback = new FirebaseRepository.OperationCallback() {
            @Override
            public void onSuccess(String id) {
                progressBar.setVisibility(android.view.View.GONE);
                startActivity(new Intent(LoginActivity.this, MovieListActivity.class));
                finish();
            }

            @Override
            public void onError(Exception e) {
                progressBar.setVisibility(android.view.View.GONE);
                Toast.makeText(LoginActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        };

        if (isLogin) {
            repository.login(email, password, callback);
        } else {
            repository.register(email, password, callback);
        }
    }

    private boolean isValid(String email, String password) {
        if (TextUtils.isEmpty(email) || !email.contains("@")) {
            emailInput.setError("Email không hợp lệ");
            return false;
        }

        if (TextUtils.isEmpty(password) || password.length() < 6) {
            passwordInput.setError("Mật khẩu tối thiểu 6 ký tự");
            return false;
        }
        return true;
    }
}
