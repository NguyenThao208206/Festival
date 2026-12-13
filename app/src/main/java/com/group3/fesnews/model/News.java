package com.group3.fesnews.model;

public class News {
    private String id;
    private String fesId;
    private String title;
    private String summary;
    private String articleUrl;
    private String imageUrl;
    private String sourceName;
    private long publishedAt;
    private String status;

    public News() {}

    public News(String id, String fesId, String title, String summary,
                String articleUrl, String imageUrl, String sourceName,
                long publishedAt, String status) {
        this.id = id;
        this.fesId = fesId;
        this.title = title;
        this.summary = summary;
        this.articleUrl = articleUrl;
        this.imageUrl = imageUrl;
        this.sourceName = sourceName;
        this.publishedAt = publishedAt;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getFesId() { return fesId; }
    public void setFesId(String fesId) { this.fesId = fesId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public String getArticleUrl() { return articleUrl; }
    public void setArticleUrl(String articleUrl) { this.articleUrl = articleUrl; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getSourceName() { return sourceName; }
    public void setSourceName(String sourceName) { this.sourceName = sourceName; }

    public long getPublishedAt() { return publishedAt; }
    public void setPublishedAt(long publishedAt) { this.publishedAt = publishedAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}