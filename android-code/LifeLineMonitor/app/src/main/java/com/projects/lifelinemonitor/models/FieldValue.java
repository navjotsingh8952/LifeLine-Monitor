package com.projects.lifelinemonitor.models;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

public class FieldValue {

    private String value;

    @SerializedName(value = "time",          /* inside snapshot */
            alternate = "last_update_time") // single‑field API
    private String timestamp;

    public String getValue() {
        return value;
    }

    public String getTimestamp() {
        return timestamp;
    }

    @NonNull
    @Override
    public String toString() {
        return "FieldValue{" +
                "value='" + value + '\'' +
                ", timestamp='" + timestamp + '\'' + '}';
    }
}