package com.group3.fesnews.controller;

import android.content.Context;
import com.group3.fesnews.db.BookmarkDao;
import java.util.HashSet;
import java.util.Set;

public class BookmarkService {

    private final BookmarkDao bookmarkDao;


    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    public BookmarkService(BookmarkDao bookmarkDao) {
        this.bookmarkDao = bookmarkDao;
    }


    public void addBookmark(
            String accountId,
            String festivalId,
            Callback<Boolean> callback) {

        executor.execute(() -> {
            try {
                Bookmark bookmark = new Bookmark(
                        UUID.randomUUID().toString(),
                        accountId,
                        festivalId,
                        System.currentTimeMillis()
                );

                long result = bookmarkDao.insert(bookmark);

                boolean success = result != -1;

                mainHandler.post(() ->
                        callback.onSuccess(success)
                );

            } catch (Exception e) {
                mainHandler.post(() ->
                        callback.onError(e)
                );
            }
        });
    }

    public void removeBookmark(
            String accountId,
            String festivalId,
            Callback<Boolean> callback) {

        executor.execute(() -> {
            try {
                int rows = bookmarkDao.delete(
                        accountId, festivalId
                );

                boolean success = rows > 0;

                mainHandler.post(() ->
                        callback.onSuccess(success)
                );

            } catch (Exception e) {
                mainHandler.post(() ->
                        callback.onError(e)
                );
            }
        });
    }

    public void getBookmarksByAccount(
            String accountId,
            Callback<List<Bookmark>> callback) {

        executor.execute(() -> {
            try {
                List<Bookmark> bookmarks =
                        bookmarkDao.getByAccount(accountId);

                mainHandler.post(() ->
                        callback.onSuccess(bookmarks)
                );

            } catch (Exception e) {
                mainHandler.post(() ->
                        callback.onError(e)
                );
            }
        });
    }

    public void isBookmarked(
            String accountId,
            String festivalId,
            Callback<Boolean> callback) {

        executor.execute(() -> {
            try {
                boolean exists =
                        bookmarkDao.isBookmarked(
                                accountId, festivalId
                        ) > 0;

                mainHandler.post(() ->
                        callback.onSuccess(exists)
                );

            } catch (Exception e) {
                mainHandler.post(() ->
                        callback.onError(e)
                );
            }
        });
    }

    public void shutdown() {
        executor.shutdown();
    }
}
