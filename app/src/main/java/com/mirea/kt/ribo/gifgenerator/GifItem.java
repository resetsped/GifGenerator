package com.mirea.kt.ribo.gifgenerator;

public class GifItem {

    private final String id;
    private final String title;
    private final String gifUrl;
    private final String originalUrl;
    private boolean isFavorite;

    public GifItem(String id, String title, String gifUrl, String originalUrl) {
        this.id = id;
        this.title = title;
        this.gifUrl = gifUrl;
        this.originalUrl = originalUrl;
        this.isFavorite = false;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getGifUrl() {
        return gifUrl;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public boolean isFavorite() {
        return isFavorite;
    }

    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }
}