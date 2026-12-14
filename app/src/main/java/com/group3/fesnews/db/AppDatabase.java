package com.group3.fesnews.db;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(
    entities = {
        Bookmark.class,
        Notification.class
    },
    version = 2,
    exportSchema = false
)

public abstract class AppDatabase extends RoomDatabase {
    public abstract BookmarkDao bookmarkDao();
    public abstract NotificationDao notificationDao();
}
