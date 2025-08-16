package com.projects.lifelinemonitor.models;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Whole‑channel snapshot:      GET .../get_fields.php?id={uuid}[&os=1]
 */
public class ChannelSnapshot {
    private String id;
    private Map<String, List<FieldValue>> fields;

    public String getId() {
        return id;
    }

    public Map<String, List<FieldValue>> getFields() {
        return fields;
    }
}
