package com.example.agritaskplanner;

public class AgriTask {
    // long is the standard type for SQLite primary keys
    private long id;
    private String name;
    private String priority;
    private String scheduleDate;

    // Constructor used when loading from the database
    public AgriTask(long id, String name, String priority, String scheduleDate) {
        this.id = id;
        this.name = name;
        this.priority = priority;
        this.scheduleDate = scheduleDate;
    }

    // Constructor used when creating a NEW task (ID will be set by the DB)
    public AgriTask(String name, String priority, String scheduleDate) {
        this(-1, name, priority, scheduleDate);
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return name; }
    public String getPriority() { return priority; }
    public String getScheduleDate() { return scheduleDate; }

    @Override
    public String toString() {
        // Format for display in the ListView
        return "[" + scheduleDate + "] " + name + " (" + priority + ")";
    }
}