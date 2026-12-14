package com.group3.fesnews.db;

public interface BookmarkDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insert(Bookmark bookmark);

    @Query("DELETE FROM bookmarks " +
           "WHERE accountId = :accountId " +
           "AND festivalId = :festivalId")
    int delete(String accountId, String festivalId);

    @Query("SELECT * FROM bookmarks " +
           "WHERE accountId = :accountId " +
           "ORDER BY savedAt DESC")
    List<Bookmark> getByAccount(String accountId);


    @Query("SELECT COUNT(*) FROM bookmarks " +
           "WHERE accountId = :accountId " +
           "AND festivalId = :festivalId")
    int isBookmarked(String accountId, String festivalId);
}
