package com.adamsmc.kanban.model;

import java.util.UUID;

public class KanbanTask {
    private final String id;
    private String title;
    private String assignee;
    private TaskStatus status;
    private final long createdAt;

    public KanbanTask(String id, String title, String assignee, TaskStatus status, long createdAt) {
        this.id = id;
        this.title = title;
        this.assignee = assignee;
        this.status = status;
        this.createdAt = createdAt;
    }

    public static KanbanTask create(String title, String assignee) {
        String shortId = UUID.randomUUID().toString().substring(0, 8);
        return new KanbanTask(shortId, title, assignee, TaskStatus.TODO, System.currentTimeMillis());
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAssignee() {
        return assignee;
    }

    public void setAssignee(String assignee) {
        this.assignee = assignee;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public long getCreatedAt() {
        return createdAt;
    }
}
