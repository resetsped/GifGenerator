package com.mirea.kt.ribo.gifgenerator;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";

    private TextInputEditText etLogin;
    private TextInputEditText etPassword;
    private TextInputEditText etGroup;
    private ProgressBar progressBar;
    private AuthApiClient authApiClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        Log.d(TAG, "LoginActivity запущена");
        initViews();
        authApiClient = new AuthApiClient();
        findViewById(R.id.btnLogin).setOnClickListener(v -> performLogin());
    }

    private void initViews() {
        etLogin = findViewById(R.id.etLogin);
        etPassword = findViewById(R.id.etPassword);
        etGroup = findViewById(R.id.etGroup);
        progressBar = findViewById(R.id.progressBar);
    }

    private void performLogin() {
        String login = etLogin.getText() != null ? etLogin.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";
        String group = etGroup.getText() != null ? etGroup.getText().toString().trim() : "";

        if (login.isEmpty() || password.isEmpty() || group.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_empty_fields), Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d(TAG, "Попытка авторизации: логин=" + login + ", группа=" + group);
        setLoadingState(true);

        authApiClient.login(login, password, group, new AuthApiClient.AuthCallback() {
            @Override
            public void onSuccess(TaskResponse taskResponse) {
                Log.d(TAG, "Авторизация успешна");
                runOnUiThread(() -> {
                    setLoadingState(false);
                    navigateToTask(taskResponse);
                });
            }

            @Override
            public void onError(String errorMessage) {
                Log.e(TAG, "Ошибка авторизации: " + errorMessage);
                runOnUiThread(() -> {
                    setLoadingState(false);
                    Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void setLoadingState(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        findViewById(R.id.btnLogin).setEnabled(!isLoading);
    }

    private void navigateToTask(TaskResponse taskResponse) {
        Intent intent = new Intent(this, TaskActivity.class);
        intent.putExtra("variant", taskResponse.getVariant());
        intent.putExtra("app_name", taskResponse.getAppName());
        intent.putExtra("description", taskResponse.getTaskDescription());
        startActivity(intent);
        finish();
    }
}