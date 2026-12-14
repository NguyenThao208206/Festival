package com.group3.fesnews.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface NotificationDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insertIfAbsent(Notification notification);

    @Query("SELECT * FROM notifications " +
           "WHERE accountId = :accountId " +
           "ORDER BY scheduledAt DESC")
    List<Notification> getByAccount(String accountId);

    @Query("UPDATE notifications SET isSent = 1 " +
           "WHERE id = :id")
    void markAsSent(String id);

    @Query("UPDATE notifications SET isRead = 1 " +
           "WHERE id = :id")
    void updateStatus(String id);

    @Query("DELETE FROM notifications WHERE id = :id")
    void delete(String id);

    @Query("SELECT * FROM notifications WHERE id = :id LIMIT 1")
    Notification getById(String id);
}
