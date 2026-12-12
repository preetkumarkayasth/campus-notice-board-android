package com.example.campusnoticeboard;

/**
 * Model class representing a single Notice stored in Firebase Realtime Database.
 * A no-argument constructor is required for Firebase automatic deserialization.
 */
public class Notice {

    private String title;
    private String description;
    private String createdBy;
    private long timestamp;

    public Notice() {
        // Required empty constructor for Firebase
    }

    public Notice(String title, String description, String createdBy, long timestamp) {
        this.title = title;
        this.description = description;
        this.createdBy = createdBy;
        this.timestamp = timestamp;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public long getTimestamp() {
        return timestamp;
    }
}
