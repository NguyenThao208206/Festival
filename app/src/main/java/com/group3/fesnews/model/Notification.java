package com.group3.fesnews.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "notifications")
public class Notification {
 @PrimaryKey
    private String id;

    private String accountId;
    private String fesId;
    private String title;
    private String message;
    private long scheduledAt;
    private boolean isSent;
    private boolean isRead;

    public Notification(
            String id,
            String accountId,
            String fesId,
            String title,
            String message,
            long scheduledAt,
            boolean isSent,
            boolean isRead
    ) {
        this.id = id;
        this.accountId = accountId;
        this.fesId = fesId;
        this.title = title;
        this.message = message;
        this.scheduledAt = scheduledAt;
        this.isSent = isSent;
        this.isRead = isRead;
    }

    public String getId() {
        return id;
    }

    public String getAccountId() {
        return accountId;
    }

    public String getFesId() {
        return fesId;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public long getScheduledAt() {
        return scheduledAt;
    }

    public boolean isSent() {
        return isSent;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setSent(boolean sent) {
        isSent = sent;
    }

    public void setRead(boolean read) {
        isRead = read;
    }
}
