package com.projects.lifelinemonitor.models;

import java.util.HashMap;
import java.util.Map;

public class ThresholdRequest {
    public String id;
    public Map<String, String> fields;

    public ThresholdRequest(String id, int temp, int heart, int oxy) {
        this.id = id;
        this.fields = new HashMap<>();
        fields.put("th_temperature", String.valueOf(temp));
        fields.put("th_heart_rate", String.valueOf(heart));
        fields.put("th_blood_oxygen", String.valueOf(oxy));
    }
}