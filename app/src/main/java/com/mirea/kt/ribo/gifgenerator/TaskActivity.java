package com.mirea.kt.ribo.gifgenerator;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class TaskActivity extends AppCompatActivity {

    private static final String TAG = "TaskActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task);
        Log.d(TAG, "TaskActivity запущена");
        displayTaskInfo();
        findViewById(R.id.btnContinue).setOnClickListener(v -> navigateToMain());
    }

    private void displayTaskInfo() {
        int variant = getIntent().getIntExtra("variant", 0);
        String appName = getIntent().getStringExtra("app_name");
        String description = getIntent().getStringExtra("description");

        Log.d(TAG, "Отображение задания: вариант=" + variant + ", приложение=" + appName);

        TextView tvVariant = findViewById(R.id.tvVariant);
        TextView tvAppName = findViewById(R.id.tvAppName);
        TextView tvDescription = findViewById(R.id.tvDescription);

        tvVariant.setText(String.valueOf(variant));
        tvAppName.setText(appName != null ? appName : "");
        tvDescription.setText(description != null ? description : "");
    }

    private void navigateToMain() {
        Log.d(TAG, "Переход к главному экрану");
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}