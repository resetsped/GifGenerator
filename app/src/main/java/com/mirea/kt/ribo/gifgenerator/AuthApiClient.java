package com.mirea.kt.ribo.gifgenerator;

import android.util.Log;

import com.google.gson.Gson;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class AuthApiClient {

    private static final String TAG = "AuthApiClient";
    private static final String AUTH_URL = "https://android-for-students.ru/coursework/login.php";

    private final OkHttpClient httpClient;
    private final Gson gson;

    public interface AuthCallback {
        void onSuccess(TaskResponse taskResponse);
        void onError(String errorMessage);
    }

    public AuthApiClient() {
        httpClient = new OkHttpClient();
        gson = new Gson();
    }

    public void login(String login, String password, String group, AuthCallback callback) {
        Log.d(TAG, "Начало авторизации, логин: " + login + ", группа: " + group);
        RequestBody requestBody = new FormBody.Builder()
                .add("lgn", login)
                .add("pwd", password)
                .add("g", group)
                .build();
        Request request = new Request.Builder()
                .url(AUTH_URL)
                .post(requestBody)
                .build();
        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "Ошибка сети при авторизации: " + e.getMessage());
                callback.onError("Ошибка сети: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseBody = response.body().string();
                Log.d(TAG, "Ответ сервера авторизации: " + responseBody);
                try {
                    TaskResponse taskResponse = gson.fromJson(responseBody, TaskResponse.class);
                    if (taskResponse.getResultCode() == -1) {
                        String errorMsg = taskResponse.getError() != null
                                ? taskResponse.getError() : "Неверные данные";
                        Log.w(TAG, "Авторизация отклонена: " + errorMsg);
                        callback.onError(errorMsg);
                    } else {
                        Log.d(TAG, "Авторизация успешна, вариант: " + taskResponse.getVariant());
                        callback.onSuccess(taskResponse);
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Ошибка обработки ответа авторизации: " + e.getMessage());
                    callback.onError("Ошибка обработки ответа сервера");
                }
            }
        });
    }
}