package com.group3.fesnews.controller;

import android.content.Context;
import com.group3.fesnews.db.BookmarkDao;
import java.util.HashSet;
import java.util.Set;

public class BookmarkService {
    private BookmarkDao bookmarkDao;
    private static final Set<String> bookmarkedFesIds = new HashSet<>();

    public boolean toggleBookmark(Context ctx, String accountId, String fesId) {
        String key = accountId + "_" + fesId;
        if (bookmarkedFesIds.contains(key)) {
            bookmarkedFesIds.remove(key);
            return false;
        } else {
            bookmarkedFesIds.add(key);
            return true;
        }
    }

    public boolean isBookmarked(String accountId, String fesId) {
        return bookmarkedFesIds.contains(accountId + "_" + fesId);
    }
}
