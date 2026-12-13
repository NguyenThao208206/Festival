// controller/NewsService.java
package com.group3.fesnews.controller;

import android.os.Handler;
import android.os.Looper;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.group3.fesnews.db.Callback;
import com.group3.fesnews.model.News;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class NewsService {
    private static final String COLLECTION_NEWS = "news";
    private static final String DEFAULT_RSS_URL = "https://thanhnien.vn/rss/van-hoa.rss";

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final RssParser rssParser = new RssParser();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public void syncRssNews(Callback<List<News>> callback) {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<News> parsed = rssParser.fetchAndParse(DEFAULT_RSS_URL);
            for (News item : parsed) {
                db.collection(COLLECTION_NEWS).document(item.getId()).set(item);
            }
            mainHandler.post(() -> {
                if (callback != null) callback.onSuccess(parsed);
            });
        });
    }

    public void getPendingNews(Callback<List<News>> callback) {
        db.collection(COLLECTION_NEWS)
                .whereEqualTo("status", "PENDING")
                .get()
                .addOnSuccessListener(snap -> {
                    List<News> list = new ArrayList<>();
                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        News n = doc.toObject(News.class);
                        if (n != null) {
                            n.setId(doc.getId());
                            list.add(n);
                        }
                    }
                    if (list.isEmpty()) {
                        syncRssNews(callback);
                    } else if (callback != null) {
                        callback.onSuccess(list);
                    }
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onError(e);
                });
    }

    public void approveNews(String newsId, Callback<Void> callback) {
        db.collection(COLLECTION_NEWS).document(newsId)
                .update("status", "APPROVED")
                .addOnSuccessListener(unused -> {
                    if (callback != null) callback.onSuccess(null);
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onError(e);
                });
    }

    public void getApprovedNews(Callback<List<News>> callback) {
        db.collection(COLLECTION_NEWS)
                .whereEqualTo("status", "APPROVED")
                .get()
                .addOnSuccessListener(snap -> {
                    List<News> list = new ArrayList<>();
                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        News n = doc.toObject(News.class);
                        if (n != null) {
                            n.setId(doc.getId());
                            list.add(n);
                        }
                    }
                    if (callback != null) callback.onSuccess(list);
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onError(e);
                });
    }

    public void rejectNews(String newsId, Callback<Void> callback) {
        db.collection(COLLECTION_NEWS).document(newsId)
                .update("status", "REJECTED")
                .addOnSuccessListener(unused -> {
                    if (callback != null) callback.onSuccess(null);
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onError(e);
                });
    }
}