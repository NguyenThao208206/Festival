package com.group3.fesnews.controller;

import android.os.Handler;
import android.os.Looper;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.group3.fesnews.db.Callback;
import com.group3.fesnews.model.News;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;

public class NewsService {
    private static final String COLLECTION_NEWS = "news";
    private static final String DEFAULT_RSS_URL = "https://thanhnien.vn/rss/van-hoa.rss";

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final RssParser rssParser = new RssParser();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public void syncRssNews(Callback<List<News>> callback) {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<News> added = new ArrayList<>();
            try {
                List<News> parsed = rssParser.fetchAndParse(DEFAULT_RSS_URL);
                for (News item : parsed) {
                    DocumentSnapshot existing = Tasks.await(
                            db.collection(COLLECTION_NEWS).document(item.getId()).get());
                    if (!existing.exists()) {
                        Tasks.await(db.collection(COLLECTION_NEWS).document(item.getId()).set(item));
                        added.add(item);
                    }
                }
                mainHandler.post(() -> {
                    if (callback != null) callback.onSuccess(added);
                });
            } catch (Exception e) {
                mainHandler.post(() -> {
                    if (callback != null) callback.onError(e);
                });
            }
        });
    }

    public void getPendingNews(Callback<List<News>> callback) {
        queryByStatus("PENDING", callback);
    }

    public void getApprovedNews(Callback<List<News>> callback) {
        queryByStatus("APPROVED", callback);
    }

    // Approved News List
    public void getApprovedNewsByFestival(String fesId, Callback<List<News>> callback) {
        db.collection(COLLECTION_NEWS)
                .whereEqualTo("status", "APPROVED")
                .whereEqualTo("fesId", fesId)
                .get()
                .addOnSuccessListener(snap -> {
                    List<News> list = toNewsList(snap);
                    Collections.sort(list, (a, b) -> Long.compare(b.getPublishedAt(), a.getPublishedAt()));
                    if (callback != null) callback.onSuccess(list);
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onError(e);
                });
    }

    public void approveNews(String newsId, Callback<Void> callback) {
        approveNews(newsId, null, callback);
    }

    // Approve and add tags
    public void approveNews(String newsId, String fesId, Callback<Void> callback) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", "APPROVED");
        if (fesId != null) updates.put("fesId", fesId);
        db.collection(COLLECTION_NEWS).document(newsId)
                .update(updates)
                .addOnSuccessListener(unused -> {
                    if (callback != null) callback.onSuccess(null);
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

    private void queryByStatus(String status, Callback<List<News>> callback) {
        db.collection(COLLECTION_NEWS)
                .whereEqualTo("status", status)
                .get()
                .addOnSuccessListener(snap -> {
                    List<News> list = toNewsList(snap);
                    Collections.sort(list, (a, b) -> Long.compare(b.getPublishedAt(), a.getPublishedAt()));
                    if (callback != null) callback.onSuccess(list);
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onError(e);
                });
    }

    private List<News> toNewsList(QuerySnapshot snap) {
        List<News> list = new ArrayList<>();
        for (DocumentSnapshot doc : snap.getDocuments()) {
            News n = doc.toObject(News.class);
            if (n != null) {
                n.setId(doc.getId());
                list.add(n);
            }
        }
        return list;
    }
}
