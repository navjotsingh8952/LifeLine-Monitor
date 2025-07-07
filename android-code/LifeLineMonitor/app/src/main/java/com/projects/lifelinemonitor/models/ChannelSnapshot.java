package com.projects.lifelinemonitor.models;

import androidx.annotation.NonNull;

import java.util.Map;

/**
 * Whole‑channel snapshot:      GET .../get_fields.php?id={uuid}[&os=1]
 */
public class ChannelSnapshot {
    private String id;
    private Map<String, FieldValue> fields;

    public String getId() {
        return id;
    }

    public Map<String, FieldValue> getFields() {
        return fields;
    }
}
