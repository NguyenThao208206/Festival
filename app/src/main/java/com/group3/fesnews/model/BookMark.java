package com.group3.fesnews.model;

import androidx.annotation.NonNull;
import androidx.room.PrimaryKey;
import androidx.room.Entity;
import androidx.room.Index;

@Entity(
    tableName = "bookmarks",
    indices = {
        @Index(
            value = {"accountId", "festivalId"},
            unique = true
        )
    }
)
public class Bookmark {

    @PrimaryKey
    private String id;

    private String accountId;
    private String festivalId;
    private long savedAt;

    public Bookmark(String id, String accountId,
                    String festivalId, long savedAt) {
        this.id = id;
        this.accountId = accountId;
        this.festivalId = festivalId;
        this.savedAt = savedAt;
    }

    public String getId() {
        return id;
    }

    public String getAccountId() {
        return accountId;
    }

    public String getFestivalId() {
        return festivalId;
    }

    public long getSavedAt() {
        return savedAt;
    }
}