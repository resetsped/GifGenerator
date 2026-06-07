package com.mirea.kt.ribo.gifgenerator;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class GifShareHelper {

    private static final String TAG = "GifShareHelper";
    private final ExecutorService executor;
    private final Handler mainHandler;

    public interface ShareCallback {
        void onReady(Intent shareIntent);
        void onError(String message);
    }

    public GifShareHelper() {
        executor = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    public void prepareShareIntent(Context context, GifItem gifItem, ShareCallback callback) {
        executor.execute(() -> {
            try {
                File gifFile = downloadGifToCache(context, gifItem);
                Uri gifUri = FileProvider.getUriForFile(context,
                        context.getPackageName() + ".fileprovider", gifFile);
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("image/gif");
                shareIntent.putExtra(Intent.EXTRA_STREAM, gifUri);
                shareIntent.putExtra(Intent.EXTRA_TEXT, "GIF: " + gifItem.getTitle());
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                Log.d(TAG, "GIF готова к отправке: " + gifItem.getId());
                mainHandler.post(() -> callback.onReady(Intent.createChooser(shareIntent, "Поделиться GIF")));
            } catch (IOException e) {
                Log.e(TAG, "Ошибка при подготовке GIF к отправке: " + e.getMessage());
                mainHandler.post(() -> callback.onError("Не удалось подготовить файл: " + e.getMessage()));
            }
        });
    }

    private File downloadGifToCache(Context context, GifItem gifItem) throws IOException {
        File cacheDir = new File(context.getCacheDir(), "gif_cache");
        if (!cacheDir.exists()) {
            cacheDir.mkdirs();
        }
        File gifFile = new File(cacheDir, gifItem.getId() + ".gif");
        if (gifFile.exists()) {
            return gifFile;
        }
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder().url(gifItem.getOriginalUrl()).build();
        Response response = client.newCall(request).execute();
        if (!response.isSuccessful()) {
            throw new IOException("Ошибка загрузки: " + response.code());
        }
        InputStream inputStream = response.body().byteStream();
        FileOutputStream outputStream = new FileOutputStream(gifFile);
        byte[] buffer = new byte[4096];
        int bytesRead;
        while ((bytesRead = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, bytesRead);
        }
        outputStream.close();
        inputStream.close();
        Log.d(TAG, "GIF загружена в кэш: " + gifFile.getAbsolutePath());
        return gifFile;
    }
}