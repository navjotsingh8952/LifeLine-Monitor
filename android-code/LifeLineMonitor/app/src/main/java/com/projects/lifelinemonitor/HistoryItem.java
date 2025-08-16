package com.projects.lifelinemonitor;

public class HistoryItem {
    private String timestamp;
    private String reading;

    public HistoryItem(String timestamp, String reading) {
        this.timestamp = timestamp;
        this.reading = reading;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getReading() {
        return reading;
    }
}

