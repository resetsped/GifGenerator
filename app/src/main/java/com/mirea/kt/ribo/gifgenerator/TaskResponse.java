package com.mirea.kt.ribo.gifgenerator;

public class TaskResponse {

    private int result_code;
    private String error;
    private int variant;
    private String app_name;
    private String task_description;

    public int getResultCode() {
        return result_code;
    }

    public String getError() {
        return error;
    }

    public int getVariant() {
        return variant;
    }

    public String getAppName() {
        return app_name;
    }

    public String getTaskDescription() {
        return task_description;
    }
}