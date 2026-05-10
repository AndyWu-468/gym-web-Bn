package com.gymtracker.model.dto.request;

public class SessionCreateRequest {

    private String name;
    private String notes;
    private String startedAt;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getStartedAt() { return startedAt; }
    public void setStartedAt(String startedAt) { this.startedAt = startedAt; }
}
